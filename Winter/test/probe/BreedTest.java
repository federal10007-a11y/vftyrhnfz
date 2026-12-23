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
    static void hunt(ServerPlayer monster){
        var f=server.getPlayerList().getPlayers().stream().filter(e->e.getTags().contains("farmer")).findFirst().orElseThrow();
        check(score("eventstate")==0 && score("due")>=2640 && score("due")<=3840,"early night reschedule");
        command("tp @a[tag=farmer] -10.5 64 8.5");
        command("scoreboard players set @a[tag=farmer] safe 0");
        command("execute as @a[tag=farmer] run trigger coverkey set 1");
        syncAction.accept(f);
        check(value(f,"hiding")==240 && f.getTags().contains("sheltered"),"hide in hay");
        int hp=value(f,"lives");
        monster.teleportTo(-10.5,64,7.85);
        tick(1);
        check(value(f,"lives")==hp,"sheltered from contact");
        command("execute as @a[tag=beast] run trigger coverkey set 1");
        syncAction.accept(monster);
        check(value(f,"lives")==hp-7 && value(f,"hidecd")==400 && !f.getTags().contains("sheltered"),"search and cooldown");
        command("tp @a[tag=beast] -25.5 64 8.5");
        command("tp @a[tag=farmer] 23.5 64 -42.5");
        tick(1);
        command("execute as @a[tag=farmer] run trigger coverkey set 1");
        syncAction.accept(f);
        check(value(f,"hiding")==0,"cannot instantly hide");
        command("scoreboard players set @a hidecd 0");tick(1);
        command("execute as @a[tag=farmer] run trigger coverkey set 1");
        syncAction.accept(f);
        check(value(f,"cover")==2,"wardrobe");
        for(int i=0;i<240;i++)syncAction.accept(f);
        check(value(f,"hidecd")==400 && value(f,"hiding")==0,"timeout");
        command("scoreboard players set #event farm 2");
        command("scoreboard players operation #clock farm = #warn farm");
        int coins=value(f,"coins");
        tick(1);check(score("eventstate")==1,"five second warning");
        command("scoreboard players operation #clock farm = #due farm");
        tick(2);check(score("eventstate")==2 && value(f,"coins")==coins+2,"event once");
        command("scoreboard players set #clock farm 1601");tick(1);
        check(score("zone")==132 && score("eventstate")==3,"bell");
        command("scoreboard players set #clock farm 251");tick(1);
        check(score("zone")==29,"shrinking ring");
        command("scoreboard players set #clock farm 101");tick(1);
        check(score("zone")==18,"last five seconds in plaza");
        command("tp @a[tag=farmer] 70.5 64 0.5");
        syncAction.accept(f);check(value(f,"outside")==1,"border warning");
        int before=value(f,"lives");
        var spot=f.position();
        command("scoreboard players set @a[tag=farmer] outside 19");
        syncAction.accept(f);
        check(value(f,"lives")==before-3 && f.position().distanceToSqr(spot)<.001 && !f.isSpectator(),"zone deals damage without teleport");
        command("tp @a[tag=farmer] 0.5 64 15.5");
        for(int i=0;i<22;i++)syncAction.accept(f);
        check(value(f,"outside")==0 && value(f,"lives")==before-3,"inside ring is safe");
        monster.teleportTo(70.5,64,4.5);
        command("scoreboard players set @a[tag=beast] lives 2");
        command("scoreboard players set @a[tag=beast] outside 19");
        var beastSpot=monster.position();
        syncAction.accept(monster);
        check(monster.isSpectator() && monster.position().distanceToSqr(beastSpot)<.001,"zone eliminates monster without teleport");
        System.out.println("PASS: hay, wardrobe, search, timeout and visible ring mechanics without teleport");
    }
    static void test(){
        for(int id=1;id<=5;id++){
            command("execute as @a run trigger pick set "+id);tick(1);
            var first=server.getPlayerList().getPlayers().getFirst();
            first.teleportTo(-4.5,68,1115.5);tick(40);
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
            if(id==3 || id==4){
                check(score("due")>=2940 && score("due")<=6300,"day event window");
                command("scoreboard players set #event farm "+(id==3?1:3));
                command("scoreboard players operation #clock farm = #due farm");
                int remaining=value(p,"skillcd");
                tick(1);
                check(score("eventstate")==2,"day event");
                if(id==3)check(p.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(ResourceLocation.fromNamespaceAndPath("farm","wind")),"wind bonus");
                else check(value(p,"skillcd")==remaining-2,"fast rhythm");
            }
            command("scoreboard players set @a[tag=beast] food 10");
            command("execute as @a[tag=beast] run trigger awaken");tick(1);
            int cap=new int[]{0,20,20,18,28,20}[id];
            check(score("phase")==2 && value(p,"hpmax")==cap,"full night "+id);
            if(id==3 || id==4){
                check(score("eventstate")==3 && !p.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(ResourceLocation.fromNamespaceAndPath("farm","wind")),"one event and wind reset");
                System.out.println("PASS: day event, cleanup, no night repeat "+id);
            }
            verifyHealth.accept(p,cap);
            check(p.getAttribute(Attributes.SCALE).hasModifier(ResourceLocation.fromNamespaceAndPath("farm","form_"+id)),"render sync "+id);
            p.teleportTo(.5,64,16.5);p.setYRot(0);p.yHeadRot=0;
            command("tp @a[tag=farmer] -12.5 64 16.5");
            if(id==1){
                var defender=server.getPlayerList().getPlayers().stream().filter(e->e.getTags().contains("farmer")).findFirst().orElseThrow();
                defender.teleportTo(.5,64,18.75);
                command("scoreboard players set @a[tag=farmer] safe 0");
                command("setblock 0 65 17 stone");use(p,5);
                check(value(defender,"lives")==24 && value(p,"note")==6,"wall blocks claw");
                command("setblock 0 65 17 air");tick(10);
                check(value(defender,"lives")==24,"outside touch range");
                use(p,5);
                check(value(defender,"lives")==17 && value(p,"note")==1,"manual claw at edge");
                defender.teleportTo(.5,65,18);tick(10);use(p,5);
                check(value(defender,"lives")==17 && value(p,"note")==5,"click respects immunity");
                command("scoreboard players set @a[tag=farmer] safe 0");
                command("give @a[tag=farmer] minecraft:leather_chestplate[minecraft:custom_data={farm_kit:1,farm_round:"+score("id")+"}]");farm.FarmRound.tick(defender);tick(1);
                check(value(defender,"lives")==17 && value(p,"note")==2&&value(defender,"vest")==0,"step and vest");
                command("tp @a[tag=farmer] -12.5 64 16.5");
                System.out.println("PASS: night click, step, wall, vest and immunity");
            }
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
            if(id==1)hunt(p);
            command("function farm:finish");tick(120);settle.run();
            check(!farm.Mask.night(p)&&!p.getTags().contains("veiled"),"round reset");
            System.out.println("PASS: class "+id+" day, night and cleanup");
        }
    }
}
