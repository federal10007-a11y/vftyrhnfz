package farm;

import static farm.FarmRound.*;
import static farm.Powers.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class Hunt {
    // Shared with valley.mjs. Entrances face south.
    static final int[][] DOORS={{-11,6},{23,-44},{-34,-31},{-82,-43},{-54,12},{-74,-11},{-25,37},{-52,24},{71,-20},{85,44},{31,29},{-23,44}};
    static int nearest(double x,double z){
        int best=0;
        double d=Double.MAX_VALUE;
        for(int i=0;i<DOORS.length;i++){
            int[] a=DOORS[i];
            double n=Math.hypot(x-a[0]-.5,z-a[1]-.5);
            if(n<d){best=i;d=n;}
        }
        return best;
    }
    static void move(ServerPlayer p,Vec3 v,float yaw){
        p.connection.teleport(v.x,v.y,v.z,yaw,p.getXRot());
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance=0;
    }
    private static void leave(ServerPlayer p){
        run(p,"function farm:leave_cover");
        hint(p,"Ты снаружи • укрытие через 20 с");
    }
    static void tick(ServerPlayer p,int role){
        boolean use=score(p,"coverkey")>0;
        if(use)set(p,"coverkey",0);
        int radius=global(p,"zone");
        if(radius>0)ring(p,radius);
        int cover=score(p,"cover");
        if(cover>0){
            int[] a=DOORS[cover-1];
            Vec3 seat=new Vec3(a[0]+.5,64,a[1]+.5);
            int left=score(p,"hiding")-1;
            if(use||left<=0||score(p,"outside")>0){leave(p);return;}
            if(p.distanceToSqr(seat)>.01)move(p,seat,p.getYRot());
            set(p,"hiding",left);
            return;
        }
        int i=nearest(p.getX(),p.getZ());
        int[] a=DOORS[i];
        Vec3 seat=new Vec3(a[0]+.5,64,a[1]+.5);
        boolean near=p.distanceToSqr(seat)<=12.25 && Math.abs(p.getY()-64)<1.65;
        set(p,"spot",near?i+1:0);
        if(!use)return;
        if(!near){hint(p,"Подойди к голубому фонарю • "+Math.round(Math.sqrt(p.distanceToSqr(seat)))+" м");return;}
        if(score(p,"hidecd")>0||tag(p,"repelled")){hint(p,"Подожди окончания отсчёта");return;}
        if(score(p,"outside")>0||radius>0&&Math.hypot(a[0],a[1])>radius){hint(p,"За кольцом укрытие закрыто");return;}
        ServerPlayer occupant=null;
        for(var other:p.serverLevel().players())if(tag(other,"sheltered")&&score(other,"cover")==i+1)occupant=other;
        if(role==2){
            if(tag(p,"veiled"))run(p,"function farm:unveil");
            set(p,"hidecd",60);
            sound(p,"block.barrel.open");
            if(occupant==null){hint(p,"Пусто");return;}
            leave(occupant);
            hint(occupant,"Тебя нашли!");
            hint(p,"Нашёл фермера!");
            if(score(occupant,"safe")==0)strike(p,occupant);
            return;
        }
        if(occupant!=null){hint(p,"Уже занято");return;}
        set(p,"cover",i+1);
        set(p,"hiding",240);
        p.addTag("sheltered");
        run(p,"attribute @s minecraft:generic.scale modifier add farm:shelter 0 add_value");
        run(p,"effect give @s invisibility infinite 0 true");
        move(p,seat,0);
        hint(p,"Ты спрятался • X для выхода");
    }
    static void ring(ServerPlayer p,int r){
        double x=p.getX()-.5,z=p.getZ()-.5,d=Math.hypot(x,z);
        int ticks=score(p,"outside");
        if(d<=r){
            if(ticks>0){set(p,"outside",0);run(p,"effect clear @s glowing");}
            return;
        }
        if(tag(p,"sheltered"))leave(p);
        if(tag(p,"veiled"))run(p,"function farm:unveil");
        if(ticks%100==0)run(p,"effect give @s glowing 6 0 true");
        set(p,"outside",++ticks);
        if(ticks<100 || ticks%5!=0)return;
        Vec3 best=null;
        double min=Double.MAX_VALUE;
        for(int[] gate:new int[][]{{12,0},{-12,0},{0,12},{0,-12}}){
            for(int j:new int[]{0,2,-2,4,-4}){
                Vec3 dest=new Vec3(.5+gate[0]+(gate[0]==0?j:0),64,.5+gate[1]+(gate[1]==0?j:0));
                double dist=p.distanceToSqr(dest);
                if(dist>=min)continue;
                var box=p.getBoundingBox().move(dest.subtract(p.position()));
                if(p.level().noCollision(p,box)&&!p.level().noCollision(p,box.move(0,-.2,0))
                    &&p.serverLevel().players().stream().noneMatch(q->q!=p&&!q.isSpectator()&&q.distanceToSqr(dest)<3)){
                    best=dest;min=dist;
                }
            }
        }
        if(best!=null){
            move(p,best,p.getYRot());
            run(p,"effect clear @s glowing");
            set(p,"outside",0);
            hint(p,"Колокол вернул тебя на площадь");
        }
    }
}
