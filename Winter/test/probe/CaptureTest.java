package farmcheck;

import net.minecraft.server.level.ServerPlayer;
import farm.Capture;
import static farmcheck.DuoTest.*;
import static farmcheck.BreedTest.value;

final class CaptureTest {
    static String name(ServerPlayer p){return p.getScoreboardName();}
    static void put(ServerPlayer p,String key,int v){
        command("scoreboard players set "+name(p)+" "+key+" "+v);
    }
    static void act(ServerPlayer p,int action){
        command("execute as "+name(p)+" run trigger power set "+action);
        syncAction.accept(p);
        tick(1);
    }
    static void run(){
        var roster=server.getPlayerList().getPlayers();
        var beasts=roster.stream().filter(p->p.getTags().contains("beast")).toList();
        var f=roster.stream().filter(p->p.getTags().contains("farmer")).findFirst().orElseThrow();
        var a=beasts.get(0);var b=beasts.get(1);
        f.teleportTo(.5,64,.5);
        put(f,"coins",12);
        EconomyTest.buy(f,5);EconomyTest.buy(f,6);
        check(value(f,"rope")==1&&value(f,"medkit")==1&&value(f,"coins")==7,"buy equipment");
        a.teleportTo(.5,64,12.5);
        b.teleportTo(.5,64,18.5);
        put(a,"food",6);
        Capture.reveal(f,a);
        tick(5);Capture.reveal(f,a);
        check(value(a,"exposed")==295&&score("phase")==1,"no refresh on hit");
        act(f,7);
        check(value(f,"rope")==1,"no tying at range");
        tick(294);
        check(value(f,"dazed")==40 && value(a,"escape")==60,"escape and shooter stun");
        Capture.reveal(f,a);
        check(value(a,"exposed")==0,"escape immunity");
        tick(60);
        f.teleportTo(.5,64,14.5);
        Capture.reveal(f,a);act(f,7);
        check(a.getTags().contains("bound")&&a.isSpectator()&&value(f,"rope")==0&&a.getCamera()==b,"capture");
        farm.TeamTick.refresh(server);
        check(farm.VoiceTeams.roster.get(a.getUUID())==2 && farm.VoiceTeams.roster.get(b.getUUID())==2
           && farm.VoiceTeams.roster.get(f.getUUID())==1,"captured monster stays in voice team");
        b.teleportTo(.5,64,14.5);
        act(b,7);
        for(int i=0;i<23;i++)syncAction.accept(b);
        b.teleportTo(.5,64,19.5);syncAction.accept(b);
        check(value(a,"knots")==1 && value(b,"untie")==0,"keep completed knot");
        b.teleportTo(.5,64,14.5);
        act(b,7);
        for(int i=0;i<40;i++)syncAction.accept(b);
        check(a.getTags().contains("beast")&&!a.isSpectator()&&value(a,"food")==6&&farm.Mask.of(a)!=null,"day rescue");
        tick(60);
        f.teleportTo(.5,64,.5);EconomyTest.buy(f,5);
        f.teleportTo(.5,64,14.5);
        Capture.reveal(f,a);act(f,7);
        check(a.isSpectator(),"repeat capture");
        put(b,"food",score("max"));
        command("execute as "+name(b)+" run trigger awaken");tick(1);
        check(score("phase")==2&&a.isSpectator()&&!farm.Mask.night(a)&&farm.Mask.night(b),"only free monster wakes");
        command("tp @a[tag=farmer] -14.5 64 16.5");
        b.teleportTo(.5,64,14.5);act(b,7);
        check(!a.isSpectator()&&farm.Mask.night(a)&&value(a,"food")==6&&value(a,"lives")>0,"instant night rescue");
        put(f,"lives",12);act(f,8);
        f.teleportTo(-10.5,64,16.5);syncAction.accept(f);
        check(value(f,"medkit")==1&&value(f,"healing")==0,"moving cancels bandage");
        act(f,8);
        for(int i=0;i<40;i++)syncAction.accept(f);
        check(value(f,"lives")==17&&value(f,"medkit")==2,"healing");
        act(f,8);check(value(f,"healing")==0,"once per round");
        command("function farm:finish");tick(120);settle.run();
        farm.TeamTick.refresh(server);
        check(farm.VoiceTeams.roster.size()==7 && farm.VoiceTeams.roster.values().stream().allMatch(side->side==0),"common lobby channel");
        check(score("phase")==0 && value(f,"medkit")==0 && !a.isSpectator(),"clean lobby");
        f.teleportTo(-4.5,68,1115.5);tick(40);
        var next=roster.stream().filter(p->p.getTags().contains("beast")).toList();
        f=roster.stream().filter(p->p.getTags().contains("farmer")).findFirst().orElseThrow();
        a=next.get(0);b=next.get(1);
        a.teleportTo(.5,64,12.5);f.teleportTo(.5,64,14.5);
        command("give "+name(f)+" minecraft:lead[minecraft:custom_data={farm_kit:4,farm_round:"+score("id")+"}]");
        Capture.reveal(f,a);act(f,7);
        Capture.reveal(f,b);tick(1);
        check(score("phase")==2&&a.isSpectator(),"last free discovery");
        command("scoreboard players set #zone farm 18");
        put(a,"lockX",7000);syncAction.accept(a);
        check(value(a,"lockX")==50&&value(a,"lockZ")==1250,"captivity follows ring");
        command("execute as "+name(b)+" run function farm:observe");
        farm.TeamTick.refresh(server);
        check(farm.VoiceTeams.roster.get(b.getUUID())==3,"dead monster to spectators");
        tick(1);
        check(score("phase")==3&&score("result")==1&&!a.isSpectator(),"last free monster defeated");
        System.out.println("PASS: 7 players, capture, escape, knots, night rescue, bandage, transfer and victory");
    }
}
