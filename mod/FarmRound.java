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
    public record Job(String name,int x,int z,int reward,boolean deliver) {}
    public static final Job[] JOBS={
        new Job("Сено в амбаре",-46,-39,3,false),
        new Job("Молоко",-78,-13,6,true),
        new Job("Шерсть",-48,23,5,true),
        new Job("Корм свиньям",-78,30,4,false),
        new Job("Яйца",-19,43,5,true),
        new Job("Почини мельницу",81,-14,5,false),
        new Job("Снопы пшеницы",43,-11,2,false),
        new Job("Сбор овощей",20,36,3,false),
        new Job("Дрова для дома",26,-46,3,false),
        new Job("Ящики в сарае",-78,-40,3,false),
        new Job("Настройка инструментов",82,40,4,false)
    };
    static final int[][] CACHES={{-21,-37},{-60,-38},{74,47}};
    public static final String[] ITEMS={"Патрон","Стёганый жилет","Сапоги","Запасной магазин","Верёвка","Аптечка"};
    public static final int[] COST={1,4,3,3,2,3};
    public static final String[] INFO={"В запас • зарядить на R","Поглотит первый удар","Быстрый бег ночью","3 патрона в запас • R","C • связать днём","J • +5 здоровья ночью"};
    public static final String UI="farm_ui";
    public static final String[] FIELDS={"phase","role","time","food","cap","wait","flash","cooldown","lives","hpmax","coins","vest","boots","safe","order","done","parcel","mode","ready","bite","lit","reason","exposed","solo","breed","wish","skillcd","growcd","dye","hidden","hay","feast","meals","stun","claw","note","noted","job0","job1","job2","round","hiding","hidecd","spot","outside","zone","event","state","eta","loaded","refill","online","rope","medkit","healing","held","untie","dazed","escape","rescue","tieX","tieZ","knots","tieTime","batch"};
    private static final Map<ServerPlayer,FarmRound> rounds=new WeakHashMap<>();
    private final int[] previous=new int[FIELDS.length];
    private final int[] boards=new int[3];
    private int round=-1, done, parcel, order, batch, found;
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
        if(item==4 && (global(p,"online")!=7||global(p,"phase")!=1||Capture.find(p,"bound")!=null)){
            feedback(p,"Верёвка нужна днём при двух монстрах",false);return;
        }
        String key=switch(item){case 0,3->"flash";case 1->"vest";case 4->"rope";case 5->"medkit";default->"boots";};
        int coins=score(p,"coins"), owned=score(p,key);
        int amount=item==3?3:1;
        if(owned+amount>((item==0||item==3)?(global(p,"phase")==2?8:6):1)){feedback(p,"Уже куплено или запас полон",false);return;}
        if(coins<COST[item]){feedback(p,"Не хватает монет",false);return;}
        if(item==0||item==3)set(p,key,owned+amount);
        else if(!p.getInventory().add(FarmKit.create(item,global(p,"id")))){
            feedback(p,"Освободи место в инвентаре",false);return;
        }
        set(p,"coins",coins-COST[item]);FarmKit.sync(p);
        feedback(p,"Куплено • "+ITEMS[item],true);
    }
    private void pay(ServerPlayer p,int slot){
        int bit=1<<slot;
        Job j=JOBS[job(order,slot)];
        done|=bit;parcel&=~bit;
        set(p,"coins",score(p,"coins")+j.reward);
        feedback(p,j.name+"  +"+j.reward+" мон.",true);
    }
    private void work(ServerPlayer p,int request){
        if(request==200000){
            if(nearMerchant(p))for(int i=0;i<3;i++)if((parcel&(1<<i))!=0)pay(p,i);
            return;
        }
        int data=request-1;
        if(data/262144!=batch)return;
        data%=262144;
        int slot=data/65536,index=data%16;
        if(slot>=3||!p.getMainHandItem().isEmpty()||((done|parcel)&(1<<slot))!=0)return;
        int k=job(order,slot),seed=Chores.seed(order,k,round+batch),old=boards[slot];
        Job j=JOBS[k];
        if(p.distanceToSqr(j.x+.5,64,j.z+.5)>10.24||old!=(data/16)%4096)return;
        int next=Chores.advance(k,seed,old,index);
        if(next==old)return;
        boards[slot]=next;
        p.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.PLAYERS,.38f,1.15f+.09f*Chores.progress(k,seed,next));
        if(Chores.progress(k,seed,next)<Chores.total(k))return;
        if(j.deliver){
            parcel|=1<<slot;
            feedback(p,"Заказ готов • ПКМ по Марте",true);
        }else pay(p,slot);
    }
    static boolean cache(ServerPlayer p,net.minecraft.core.BlockPos pos){
        int idx=-1;
        for(int i=0;i<CACHES.length;i++)if(pos.getY()==64&&pos.getX()==CACHES[i][0]&&pos.getZ()==CACHES[i][1])idx=i;
        if(idx<0)return false;
        if(global(p,"phase")!=1||!FarmKit.active(p)||p.distanceToSqr(pos.getX()+.5,64,pos.getZ()+.5)>20.25)return true;
        var r=rounds.get(p);
        if(r==null||r.round!=global(p,"id"))return true;
        int bit=1<<idx;
        if((r.found&bit)!=0){feedback(p,"Ты уже проверял эту бочку",false);return true;}
        r.found|=bit;
        set(p,"coins",score(p,"coins")+1);
        feedback(p,"Нашёл припасы • +1 монета",true);
        return true;
    }
    private void refresh(ServerPlayer p){
        if(!nearMerchant(p)||global(p,"phase")!=1)return;
        if(done!=7||parcel!=0){feedback(p,"Сначала выполни и сдай все три задания",false);return;}
        order=(order+1)%JOBS.length;batch++;
        done=parcel=0;Arrays.fill(boards,0);
        feedback(p,"Марта выдала три новых задания",true);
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
            Arrays.fill(r.boards,0);r.round=id;r.done=r.parcel=r.batch=r.found=0;
            r.order=Math.floorMod(id+score(p,"seat"),JOBS.length);
        }
        if(role==1 && FarmRules.gear(p.getOffhandItem())){
            // The prop belongs in the hotbar even after vanilla's swap-hands key.
            for(int i=0;i<9;i++)if(p.getInventory().getItem(i).isEmpty()){
                p.getInventory().setItem(i,p.getOffhandItem());
                p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,net.minecraft.world.item.ItemStack.EMPTY);
                break;
            }
        }
        FarmKit.sync(p);
        if(phase==1||phase==2)Capture.tick(p,phase);
        if(phase==2 && role>0 && !p.isSpectator() && board.getObjective("coverkey")!=null)Hunt.tick(p,role);
        if(board.getObjective("power")!=null)Powers.update(p,phase,role);
        int request=score(p,"farm_job");
        if(request!=0)set(p,"farm_job",0);
        int buy=score(p,"farm_buy");
        if(buy!=0)set(p,"farm_buy",0);
        if((phase==1 || phase==2) && role==1 && !p.isSpectator() && score(p,"dazed")==0){
            if(buy>0 && score(p,"cover")==0){
                if(buy==7)r.refresh(p);else r.buy(p,buy-1);
            }
            if(phase==1 && request>0)r.work(p,request);
        }
        int[] tie=Capture.status(p,role);
        int[] values={phase,role,global(p,"sec"),score(p,"food"),global(p,"max"),score(p,"waitsec"),
            score(p,"flash"),score(p,"cooldown"),score(p,"lives"),score(p,"hpmax"),score(p,"coins"),
            score(p,"vest"),score(p,"boots"),score(p,"safe"),r.order,r.done,r.parcel,
            global(p,"mode"),global(p,"ready"),score(p,"bite"),0,global(p,"reason"),score(p,"exposed"),global(p,"solo"),
            score(p,"breed"),score(p,"wish"),score(p,"skillcd"),score(p,"growcd"),score(p,"dye"),score(p,"hidden"),score(p,"hay"),score(p,"feast"),score(p,"meals"),
            score(p,"stunned"),score(p,"claw"),score(p,"note"),score(p,"noted"),r.boards[0],r.boards[1],r.boards[2],id,
            score(p,"hiding"),score(p,"hidecd"),score(p,"spot"),score(p,"outside"),global(p,"zone"),
            global(p,"event"),global(p,"eventstate"),(global(p,"clock")-global(p,global(p,"eventstate")<2?"due":"end")+19)/20,score(p,"loaded"),score(p,"refill"),
            global(p,"online"),score(p,"rope"),score(p,"medkit"),score(p,"healing"),p.getTags().contains("bound")?1:0,
            score(p,"untie"),score(p,"dazed"),score(p,"escape"),tie[0],tie[1],tie[2],tie[3],tie[4],r.batch};
        for(int i=0;i<values.length;i++)if(r.previous[i]!=values[i]){
            p.connection.send(new ClientboundSetScorePacket(FIELDS[i],UI,values[i],Optional.empty(),Optional.empty()));
            r.previous[i]=values[i];
        }
    }
}
