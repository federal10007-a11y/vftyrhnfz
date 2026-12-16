package farm;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.entity.npc.Villager;

public final class FarmRound {
    public record Job(String name,int x,int z,int work,int reward,boolean deliver) {}
    public static final Job[] JOBS={
        new Job("Сено в амбаре",-46,-32,65,3,false),
        new Job("Молоко",-78,-6,35,6,true),
        new Job("Шерсть",-48,30,50,5,true),
        new Job("Корм свиньям",-78,37,90,4,false),
        new Job("Яйца",-19,50,35,5,true),
        new Job("Почини мельницу",81,-6,100,5,false),
        new Job("Снопы пшеницы",29,-2,40,2,false),
        new Job("Сбор овощей",27,40,60,3,false),
        new Job("Дрова для дома",26,-38,55,3,false)
    };
    public static final String[] ITEMS={"Патрон","Стёганый жилет","Сапоги"};
    public static final int[] COST={1,4,3};
    public static final String[] INFO={"Для текущей фазы","Поглотит первый удар","Быстрый бег ночью"};
    public static final String UI="farm_ui";
    public static final String[] FIELDS={"phase","role","time","food","cap","wait","flash","cooldown","lives","hpmax","coins","vest","boots","safe","order","done","parcel","working","progress","mode","ready","bite","lit","reason","exposed","solo","breed","wish","skillcd","growcd","dye","hidden","hay","feast","meals","stun","claw","note","noted"};
    private static final Map<ServerPlayer,FarmRound> rounds=new WeakHashMap<>();
    private final int[] previous=new int[FIELDS.length];
    private int round=-1, done, parcel, working, progress, order;
    private FarmRound(){Arrays.fill(previous,Integer.MIN_VALUE);}
    public static int job(int order,int slot){
        return (order+switch(slot){case 0->0;case 1->2;default->5;})%JOBS.length;
    }
    static int score(ServerPlayer p,String key){
        var b=p.getScoreboard();
        var obj=b.getObjective(key);
        if(obj==null)return 0;
        var v=b.getPlayerScoreInfo(p,obj);
        return v==null?0:v.value();
    }
    static int global(ServerPlayer p,String key){
        var b=p.getScoreboard();
        var v=b.getPlayerScoreInfo(ScoreHolder.forNameOnly("#"+key),b.getObjective("farm"));
        return v==null?0:v.value();
    }
    static void set(ServerPlayer p,String key,int n){
        var b=p.getScoreboard();
        b.getOrCreatePlayerScore(p,b.getObjective(key)).set(n);
    }
    private static void feedback(ServerPlayer p,String text,boolean ok){
        p.displayClientMessage(Component.literal(text).withStyle(ok?net.minecraft.ChatFormatting.GOLD:net.minecraft.ChatFormatting.RED),true);
        p.playNotifySound(ok?SoundEvents.EXPERIENCE_ORB_PICKUP:SoundEvents.VILLAGER_NO,SoundSource.PLAYERS,.6f,1.1f);
    }
    private static boolean nearMerchant(ServerPlayer p){
        return p.distanceToSqr(.5,64,-1.5)<=20.25 && !p.level().getEntitiesOfClass(Villager.class,
            p.getBoundingBox().inflate(4.5),v->v.isAlive() && v.getTags().contains("farm_vendor")).isEmpty();
    }
    private void buy(ServerPlayer p,int item){
        if(!nearMerchant(p) || item<0 || item>=COST.length)return;
        String key=switch(item){case 0->"flash";case 1->"vest";default->"boots";};
        int coins=score(p,"coins"), owned=score(p,key);
        if(owned>=(item==0?(global(p,"phase")==2?8:6):1)){feedback(p,"Уже куплено или запас полон",false);return;}
        if(coins<COST[item]){feedback(p,"Не хватает монет",false);return;}
        set(p,"coins",coins-COST[item]);set(p,key,owned+1);
        if(item==2 && global(p,"phase")==2){
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,-1,0,false,false));
        }
        feedback(p,"Куплено • "+ITEMS[item],true);
    }
    private void work(ServerPlayer p){
        int selected=0;
        if(p.isShiftKeyDown()){
            for(int i=0;i<3;i++){
                if((done&(1<<i))!=0)continue;
                Job j=JOBS[job(order,i)];
                boolean carrying=(parcel&(1<<i))!=0;
                if(carrying?p.distanceToSqr(.5,64,.5)<9:p.distanceToSqr(j.x+.5,64,j.z+.5)<=5.76){
                    selected=i+1;break;
                }
            }
        }
        if(selected!=working){progress=0;working=selected;}
        if(selected==0)return;
        int i=working-1,bit=1<<i;
        Job j=JOBS[job(order,i)];
        boolean carrying=(parcel&bit)!=0;
        if(++progress<(carrying?20:j.work))return;
        if(j.deliver && !carrying){
            parcel|=bit;
            feedback(p,"Отнеси заказ в лавку • Shift у прилавка",true);
        }else{
            done|=bit;parcel&=~bit;
            set(p,"coins",score(p,"coins")+j.reward);
            feedback(p,j.name+"  +"+j.reward+" мон.",true);
        }
        working=progress=0;
    }
    public static void tick(ServerPlayer p){
        var board=p.getScoreboard();
        var ui=board.getObjective(UI);
        if(ui==null||board.getObjective("farm")==null)return;
        FarmRound r=rounds.computeIfAbsent(p,key->new FarmRound());
        if(r.previous[0]==Integer.MIN_VALUE)p.connection.send(new ClientboundSetObjectivePacket(ui,0));
        int phase=global(p,"phase"),role=p.getTags().contains("farmer")?1:p.getTags().contains("beast")?2:0;
        int id=global(p,"id");
        if(id!=r.round || phase==0){
            r.round=id;r.done=r.parcel=r.working=r.progress=0;
            r.order=Math.floorMod(id+score(p,"seat"),JOBS.length);
        }
        if(board.getObjective("power")!=null)Powers.update(p,phase,role);
        int buy=score(p,"farm_buy");
        if(buy!=0)set(p,"farm_buy",0);
        if((phase==1 || phase==2) && role==1 && !p.isSpectator()){
            if(buy>0)r.buy(p,buy-1);
            if(phase==1)r.work(p);
        }
        int[] values={phase,role,global(p,"sec"),score(p,"food"),global(p,"max"),score(p,"waitsec"),
            score(p,"flash"),score(p,"cooldown"),score(p,"lives"),score(p,"hpmax"),score(p,"coins"),
            score(p,"vest"),score(p,"boots"),score(p,"safe"),r.order,r.done,r.parcel,r.working,r.progress,
            global(p,"mode"),global(p,"ready"),score(p,"bite"),global(p,"lit"),global(p,"reason"),score(p,"exposed"),global(p,"solo"),
            score(p,"breed"),score(p,"wish"),score(p,"skillcd"),score(p,"growcd"),score(p,"dye"),score(p,"hidden"),score(p,"hay"),score(p,"feast"),score(p,"meals"),
            score(p,"stunned"),score(p,"claw"),score(p,"note"),score(p,"noted")};
        for(int i=0;i<values.length;i++)if(r.previous[i]!=values[i]){
            p.connection.send(new ClientboundSetScorePacket(FIELDS[i],UI,values[i],Optional.empty(),Optional.empty()));
            r.previous[i]=values[i];
        }
    }
}
