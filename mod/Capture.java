package farm;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static farm.FarmRound.*;
import static farm.Powers.*;

public final class Capture {
    private static void anchor(ServerPlayer p,Vec3 v){
        set(p,"lockX",(int)Math.round(v.x*100));
        set(p,"lockY",(int)Math.round(v.y*100));
        set(p,"lockZ",(int)Math.round(v.z*100));
    }
    private static Vec3 point(ServerPlayer p){
        return new Vec3(score(p,"lockX")*.01,score(p,"lockY")*.01,score(p,"lockZ")*.01);
    }
    static ServerPlayer find(ServerPlayer p,String key){
        for(var q:p.serverLevel().players())if(q!=p && tag(q,key))return q;
        return null;
    }
    private static boolean near(ServerPlayer p,Vec3 v){
        if(p.distanceToSqr(v)>10.24)return false;
        return p.level().clip(new ClipContext(p.getEyePosition(),v.add(0,.45,0),
            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
    public static void reveal(ServerPlayer shooter,ServerPlayer victim){
        if(global(shooter,"phase")!=1||!tag(shooter,"farmer")||!tag(victim,"beast")||tag(victim,"revealed")||score(victim,"escape")>0)return;
        anchor(victim,victim.position());
        set(victim,"shooter",score(shooter,"seat"));
        run(victim,"function farm:turn/check");
    }
    static void tick(ServerPlayer p,int phase){
        if(tag(p,"revealed") && phase==1){
            Vec3 v=point(p);
            if(p.distanceToSqr(v)>.035)Hunt.move(p,v,p.getYRot());
        }
        if(!tag(p,"bound"))return;
        var partner=find(p,"beast");
        if(partner!=null && p.getCamera()!=partner)p.setCamera(partner);
        int radius=global(p,"zone");
        Vec3 v=point(p);
        if(phase==2 && radius>0 && Math.hypot(v.x-.5,v.z-.5)>radius){
            anchor(p,new Vec3(.5,64,12.5));
            run(p,"tp @e[tag=farm_knot] 0.5 64 12.5");
            if(partner!=null)hint(partner,"Пленник на площади!");
        }
    }
    private static void bind(ServerPlayer p){
        var q=find(p,"revealed");
        if(q==null||!tag(q,"beast")||score(q,"exposed")<1||!near(p,q.position())){
            hint(p,"Подойди к оглушённому монстру");return;
        }
        var ally=find(q,"beast");
        if(ally==null||tag(ally,"revealed")||find(p,"bound")!=null)return;
        if(!FarmKit.consume(p,4)){hint(p,"Купи верёвку у Марты за 2 монеты");return;}
        q.removeTag("beast");q.removeTag("suspect");q.removeTag("revealed");q.addTag("bound");
        set(q,"exposed",0);set(q,"knots",0);set(q,"painted",0);
        run(q,"attribute @s minecraft:generic.movement_speed modifier remove farm:caught");
        run(q,"effect clear @s glowing");
        run(q,"summon armor_stand ~ ~ ~ {Tags:[\"farm_knot\"],Small:1b,Marker:1b,NoGravity:1b,Invulnerable:1b,Glowing:1b,CustomNameVisible:1b,CustomName:'{\"text\":\"В плену\",\"color\":\"gold\"}',ArmorItems:[{},{},{},{id:\"minecraft:carved_pumpkin\",count:1}]}");
        q.setGameMode(GameType.SPECTATOR);
        q.setCamera(ally);
        sound(p,"block.chain.place");
        hint(p,"Монстр связан");
        hint(ally,"Напарник в плену. Подойди и нажми C");
    }
    private static void release(ServerPlayer rescuer,ServerPlayer q,boolean night){
        Vec3 v=point(q);
        q.setCamera(q);
        q.setGameMode(GameType.ADVENTURE);
        q.removeTag("bound");q.addTag("beast");
        set(q,"knots",0);set(q,"escape",night?0:60);
        set(q,"power",0);set(q,"eat",0);set(q,"morph",0);set(q,"awaken",0);
        set(rescuer,"untie",0);
        run(q,"kill @e[tag=farm_knot]");
        Hunt.move(q,v,rescuer.getYRot());
        if(night){
            run(q,"function farm:turn/body");
            run(q,"effect give @s speed infinite 0 true");
            if(!q.level().noCollision(q,q.getBoundingBox()))Hunt.move(q,rescuer.position(),rescuer.getYRot());
        }else q.addTag("suspect");
        sound(q,"block.chain.break");hint(q,"Ты на свободе!");
    }
    static boolean act(ServerPlayer p,int phase,int role,int action){
        if(role==1){
            if(phase==1&&action==7){bind(p);return true;}
            if(phase==2 && (action==8||score(p,"healing")>0))return heal(p,action);
            return false;
        }
        if(role!=2)return false;
        int t=score(p,"untie");
        if(t==0 && action!=7)return false;
        var q=find(p,"bound");
        if(q==null||!near(p,point(q))||tag(p,"repelled")||tag(p,"veiled")||score(p,"bite")>0){
            set(p,"untie",0);
            if(q!=null)hint(p,"Для спасения останься рядом с пленником");
            return true;
        }
        if(phase==2){release(p,q,true);return true;}
        if(t==0){set(p,"eat",0);set(p,"morph",0);set(p,"untie",1);return true;}
        if(t<20){set(p,"untie",t+1);return true;}
        set(q,"knots",score(q,"knots")+1);
        if(score(q,"knots")==3)release(p,q,false);
        else{set(p,"untie",1);sound(p,"block.wool.break");}
        return true;
    }
    private static boolean heal(ServerPlayer p,int action){
        int t=score(p,"healing");
        if(tag(p,"sheltered") || score(p,"refill")>0 || t>0 && (p.distanceToSqr(point(p))>.25 || action!=0 || score(p,"medkit")!=1)){
            if(t>0)set(p,"healing",0);
            return action==8;
        }
        if(t==0){
            if(score(p,"medkit")!=1||score(p,"lives")>=score(p,"hpmax")){hint(p,"Нужны аптечка и неполное здоровье");return true;}
            anchor(p,p.position());set(p,"healing",40);return true;
        }
        set(p,"healing",t-1);
        if(t==1 && FarmKit.consume(p,5)){
            set(p,"lives",Math.min(score(p,"hpmax"),score(p,"lives")+5));
            sound(p,"entity.player.levelup");hint(p,"Повязка наложена");
        }
        return true;
    }
    static int[] status(ServerPlayer p,int role){
        var q=tag(p,"bound")?p:find(p,"bound");
        if(q==null && role==1)q=find(p,"revealed");
        if(q==null)return new int[5];
        Vec3 v=point(q);
        return new int[]{tag(q,"bound")?2:1,(int)Math.floor(v.x),(int)Math.floor(v.z),score(q,"knots"),score(q,"exposed")};
    }
}
