package farmcheck;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import static farmcheck.DuoTest.*;

final class BreedTest {
    static int value(ServerPlayer p,String k){
        var b=p.getScoreboard();var s=b.getPlayerScoreInfo(p,b.getObjective(k));return s==null?0:s.value();
    }
    static void use(ServerPlayer p,int n){
        command("execute as "+p.getScoreboardName()+" run trigger power set "+n);
        syncAction.accept(p);tick(1);
    }
    static void test(){
        for(int id=1;id<=5;id++){
            command("execute as @a run trigger pick set "+id);tick(1);
            var first=server.getPlayerList().getPlayers().getFirst();
            first.teleportTo(-4.5,68,91.5);tick(40);
            ServerPlayer p=server.getPlayerList().getPlayers().stream().filter(e->e.getTags().contains("beast")).findFirst().orElseThrow();
            check(value(p,"breed")==id,"manual pick "+id);
            p.teleportTo(.5,64,16.5);p.setYRot(0);p.yHeadRot=0;p.setXRot(0);
            command("tp @a[tag=farmer] -12.5 64 16.5");
            if(id==1){
                int before=value(p,"disguise");
                command("execute as @a[tag=beast] run trigger morph");tick(1);
                int after=value(p,"disguise");
                check(before!=after&&value(p,"growcd")==600,"free mimic");
                command("execute as @a[tag=beast] run trigger morph");tick(1);
                check(after==value(p,"disguise"),"morph cooldown");
            }
            if(id==2){
                for(int i=0;i<3;i++)command("execute as @a[tag=beast] at @s run function farm:feed/swallow");
                check(value(p,"food")==4,"third bonus");
            }
            if(id==5)command("scoreboard players set @a[tag=beast] food 2");
            use(p,1);
            if(id!=2)check(value(p,"skillcd")>0,"day cooldown "+id);
            if(id==5){
                check(value(p,"hidden")==40&&value(p,"food")==0,"day illusion");
                for(int j=0;j<40;j++)syncAction.accept(p);
                check(!p.getTags().contains("veiled"),"restored model");
            }
            command("scoreboard players set @a[tag=beast] food 10");
            command("execute as @a[tag=beast] run trigger awaken");tick(1);
            int cap=new int[]{0,20,20,18,28,20}[id];
            check(score("phase")==2 && value(p,"hpmax")==cap,"full night "+id);
            verifyHealth.accept(p,cap);
            check(p.getAttribute(Attributes.SCALE).hasModifier(ResourceLocation.fromNamespaceAndPath("farm","form_"+id)),"render sync "+id);
            p.teleportTo(.5,64,16.5);p.setYRot(0);p.yHeadRot=0;
            command("tp @a[tag=farmer] -12.5 64 16.5");
            if(id==2){
                command("scoreboard players set @a[tag=beast] lives 15");
                command("summon pig 0.5 64 17.5 {Tags:[\"herd\"]}");
            }
            if(id==4){
                command("setblock 2 64 16 hay_block");use(p,2);
                check(value(p,"hay")==1,"hay pickup");command("setblock 2 64 16 air");
            }
            use(p,1);
            if(id==2){
                for(int j=0;j<30;j++)syncAction.accept(p);
                check(value(p,"lives")==19,"heal");
            }
            if(id==3)check(p.getZ()>17,"dash");
            if(id==4){
                check(value(p,"hay")==0,"hay released");
                command("tp @a[tag=farmer] 0.5 64 26.5");tick(19);syncAction.accept(p);
                var farmer=server.getPlayerList().getPlayers().stream().filter(e->e.getTags().contains("farmer")).findFirst().orElseThrow();
                check(farmer.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"hay landing");
            }
            if(id==5)check(p.getTags().contains("veiled"),"night veil");
            check(value(p,"skillcd")>0,"night ability "+id);
            command("function farm:finish");tick(120);settle.run();
            check(!farm.Mask.night(p)&&!p.getTags().contains("veiled"),"round reset");
            System.out.println("PASS: class "+id+" day, night and cleanup");
        }
    }
}
