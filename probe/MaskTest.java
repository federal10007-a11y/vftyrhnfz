package farmcheck;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import farm.Mask;
import static farmcheck.DuoTest.*;

final class MaskTest {
    static void sync(ServerPlayer p) {
        MinecraftForge.EVENT_BUS.post(new TickEvent.PlayerTickEvent.Post(p));
    }
    static void hearts(ServerPlayer p,int expected){
        sync(p);
        check(p.getHealth()==expected,"hearts "+p.getHealth()+" != "+expected);
        check(!p.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("farm","pace")),"no daytime pace");
    }
    static void run(){
        var p=server.getPlayerList().getPlayers().stream().filter(q->q.getTags().contains("beast")).findFirst().orElseThrow();
        int slot=0;
        for(var mask:Mask.values()){
            command("scoreboard players set @a[tag=beast] disguise "+(++slot));
            command("execute as @a[tag=beast] run function farm:mask/apply");
            sync(p);
            check(Mask.of(p)==mask,"form");
            p.yHeadRot=p.yBodyRot; p.setXRot(-85);
            Animal a=mask.modelFor(p,null);
            double v=a.getAttributeValue(Attributes.MOVEMENT_SPEED);
            check(Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED)-v*v)<.00001,"pace "+mask+" player="+p.getAttributeValue(Attributes.MOVEMENT_SPEED)+" mob="+v);
            boolean ate=false;
            for(int i=0;i<130;i++){
                p.tickCount++;
                a=mask.modelFor(p,a);
                check(a.getXRot()>=-16,"camera pitch leak");
                boolean down=a instanceof Sheep s?s.getHeadEatPositionScale(1)>.8:a.getXRot()>15;
                if(i<58 || i>122) check(!down,"idle timing "+mask);
                ate|=down;
            }
            check(ate,"grazing "+mask);
            check(a.getXRot()<-10,"limited up look "+mask);
            float before=a.yHeadRot;
            p.setXRot(85);p.yHeadRot=a.yBodyRot+30;
            for(int j=0;j<20;j++){
                p.tickCount++;
                float old=a.getXRot();
                a=mask.modelFor(p,a);
                check(Math.abs(a.getXRot()-old)<=3.51f,"smooth head "+mask);
            }
            check(a.getXRot()>=19 && a.getXRot()<24,"down look "+mask);
            check(Math.abs(net.minecraft.util.Mth.wrapDegrees(a.yHeadRot-before))>8,"idle horizontal response "+mask);
            var start=p.position();
            p.setXRot(0);
            for(int j=0;j<60;j++){
                p.tickCount++;
                p.setPos(start.add(0,0,.05*j));
                p.yHeadRot=j<40?35:-35;
                a=mask.modelFor(p,a);
                float neck=net.minecraft.util.Mth.wrapDegrees(a.yHeadRot-a.yBodyRot);
                check(Math.abs(neck)<50,"neck limit "+mask);
                if(j==39)check(neck>12,"moving right look "+mask);
                if(j==59)check(neck< -12,"moving left look "+mask);
            }
            p.setPos(start);
            p.yHeadRot=p.yBodyRot;
        }
        p.setXRot(0);
        command("tp @a[tag=beast] @e[tag=herd,limit=1]");
        command("execute as @a[tag=beast] at @s run function farm:feed/start");
        tick(10);
        var b=server.getScoreboard();
        check(b.getPlayerScoreInfo(p,b.getObjective("food")).value()==1,"eat");
        int removed=settle();
        check(removed==2,"initial stand-in and meal "+removed);
        System.out.println("PASS: masks, moving neck, idle poses, pace and quiet removal");
    }
    static int settle(){
        var gone=new java.util.ArrayList<Animal>();
        for(var e:server.overworld().getAllEntities()) if(e instanceof Animal animal && e.getTags().contains("farm_vanish")){
            gone.add(animal);
        }
        for(var animal:gone){
            MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(animal));
            check(animal.isRemoved() && animal.deathTime==0,"quiet removal");
        }
        return gone.size();
    }
}
