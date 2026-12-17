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
        if(p.isSpectator())return;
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
        hint(p,"Ты спрятался");
    }
    static final int ZONE_DAMAGE=3, ZONE_INTERVAL=20;
    private static final net.minecraft.core.particles.DustParticleOptions EDGE=
        new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1f,.48f,.08f),1.15f);

    private static void showEdge(ServerPlayer p,int radius,double dx,double dz,double d){
        if(Math.abs(d-radius)>35||p.tickCount%8!=0)return;
        double angle=Math.atan2(dz,dx), start=angle-Math.PI;
        int points=(int)Math.ceil(2*Math.PI*radius/2.45);
        for(int n=0;n<points;n++){
            double a=start+n*(2*Math.PI/points),x=radius*Math.cos(a),z=radius*Math.sin(a);
            if(Math.hypot(x-dx,z-dz)>32)continue;
            p.serverLevel().sendParticles(p,EDGE,true,x+.5,65.75,z+.5,6,.09,1.35,.09,0);
        }
    }
    static void ring(ServerPlayer p,int r){
        double x=p.getX()-.5,z=p.getZ()-.5,d=Math.hypot(x,z);
        showEdge(p,r,x,z,d);
        int ticks=score(p,"outside");
        if(d<=r){
            if(ticks>0)set(p,"outside",0);
            return;
        }
        if(tag(p,"sheltered"))leave(p);
        if(tag(p,"veiled"))run(p,"function farm:unveil");
        if(ticks==0)hint(p,"За кольцом! Вернись внутрь, чтобы не терять здоровье");
        set(p,"outside",ticks+1);
        if((ticks+1)%ZONE_INTERVAL!=0)return;
        set(p,"healing",0);
        int hp=Math.max(0,score(p,"lives")-ZONE_DAMAGE);
        set(p,"lives",hp);
        sound(p,"entity.player.hurt");
        if(hp==0){
            hint(p,"Ночь настигла тебя за кольцом");
            run(p,"function farm:observe");
        }
    }
}
