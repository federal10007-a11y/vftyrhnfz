package farmcheck;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import java.util.*;
import static farm.FarmRound.*;
import static farmcheck.DuoTest.*;

final class EconomyTest {
    private static final Set<Integer> tested=new HashSet<>();
    private static int points(ServerPlayer p,String key){
        var b=p.getScoreboard();
        return b.getPlayerScoreInfo(p,b.getObjective(key)).value();
    }
    static void input(ServerPlayer p,int n){
        command("execute as "+p.getScoreboardName()+" run trigger farm_job set "+n);
        farm.FarmRound.tick(p);DuoTest.tick(1);
    }
    static void buy(ServerPlayer p,int item){
        command("execute as "+p.getScoreboardName()+" run trigger farm_buy set "+item);
        farm.FarmRound.tick(p);DuoTest.tick(1);
    }
    static void puzzles(){
        for(int k=0;k<JOBS.length;k++)for(int seed=0;seed<997;seed++){
            int state=0;
            for(int n=0;n<12 && farm.Chores.progress(k,seed,state)<farm.Chores.total(k);n++){
                int next=state;
                for(int i=0;i<12 && state==next;i++)next=farm.Chores.advance(k,seed,state,i);
                check(next!=state,"blocked board "+k+" seed "+seed);
                state=next;
            }
            check(farm.Chores.progress(k,seed,state)==farm.Chores.total(k),"unfinished board "+k);
        }
        System.out.println("PASS: all seeded task boards");
    }
    static void run(){
        if(tested.isEmpty())puzzles();
        var farmers=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("farmer")).toList();
        var orders=new HashSet<Integer>();
        for(var p:farmers){
            int order=(DuoTest.score("id")+points(p,"seat"))%JOBS.length;
            check(orders.add(order),"individual jobs");
            check(points(p,"coins")==0 && points(p,"vest")==0 && points(p,"boots")==0,"no carryover");
            p.teleportTo(.5,64,.5);
            buy(p,1);check(points(p,"flash")==3,"no free purchase");
            check(farm.FarmRules.gear(p.getInventory().getItem(0)),"hotbar item");
            p.getInventory().selected=1;
            command("execute as "+p.getScoreboardName()+" run trigger power set 3");
            farm.FarmRound.tick(p);DuoTest.tick(1);
            check(points(p,"flash")==3,"empty hand");
            buy(p,7);
            int coins=0;
            for(int i=0;i<3;i++){
                int k=job(order,i);
                var j=JOBS[k];
                check(server.overworld().getBlockState(new BlockPos(j.x(),64,j.z())).getBlock().toString().contains("terracotta"),"bench "+k);
                p.teleportTo(j.x()+.5,64,j.z()+2.5);
                p.setShiftKeyDown(true);
                for(int n=0;n<105;n++)farm.FarmRound.tick(p);
                p.setShiftKeyDown(false);
                check(points(p,"coins")==coins,"Shift cannot solve "+k);
                int state=0,seed=farm.Chores.seed(order,k,DuoTest.score("id"));
                int moves=0,last=0;
                while(farm.Chores.progress(k,seed,state)<farm.Chores.total(k)){
                    int next=state;
                    for(int choice=0;choice<12;choice++){
                        next=farm.Chores.advance(k,seed,state,choice);
                        if(next!=state){last=farm.Chores.message(i,state,choice);break;}
                    }
                    check(next!=state && ++moves<=12,"solvable "+k);
                    input(p,last);
                    state=next;
                    if(moves==1)input(p,last);
                }
                if(j.deliver()){
                    input(p,200000);check(points(p,"coins")==coins,"no remote delivery");
                    p.teleportTo(.5,64,.5);input(p,200000);
                }
                coins+=j.reward();
                check(points(p,"coins")==coins,"payout "+j.name());
                input(p,last);input(p,200000);
                check(points(p,"coins")==coins,"no repeated payout");
                tested.add(k);
            }
            p.teleportTo(10,64,16);buy(p,7);buy(p,2);
            check(points(p,"coins")==coins,"remote purchase denied");
            p.teleportTo(.5,64,.5);buy(p,2);buy(p,2);buy(p,3);buy(p,1);
            check(points(p,"coins")==coins-8 && points(p,"vest")==1 && points(p,"boots")==1 && points(p,"flash")==4,"three purchases and no duplicate");
            command("execute as "+p.getScoreboardName()+" at @s run function farm:caught");
            check(points(p,"vest")==0 && points(p,"safe")==40,"vest consumed");
            p.teleportTo(.5,64,.5);buy(p,7);
            p.getInventory().selected=8;
            int k=job(order+1,0),state=0,seed=farm.Chores.seed(order+1,k,DuoTest.score("id")+1);
            var nextJob=JOBS[k];
            p.teleportTo(nextJob.x()+.5,64,nextJob.z()+2.5);
            for(int n=0;n<12&&farm.Chores.progress(k,seed,state)<farm.Chores.total(k);n++){
                for(int choice=0;choice<12;choice++){
                    int next=farm.Chores.advance(k,seed,state,choice);
                    if(next==state)continue;
                    input(p,farm.Chores.message(0,state,choice));
                    input(p,262144+farm.Chores.message(0,state,choice));state=next;break;
                }
            }
            if(nextJob.deliver()) {p.teleportTo(.5,64,.5);input(p,200000);}
            check(points(p,"coins")==coins-8+nextJob.reward(),"Marta refresh unlocked a paid new job");
        }
        if(farmers.size()==2){
            var farmer=farmers.getFirst();
            farmer.teleportTo(-20.5,64,-36);
            var pos=new BlockPos(-21,64,-37);
            int balance=points(farmer,"coins");
            for(int i=0;i<2;i++){
                var click=new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(farmer,
                    net.minecraft.world.InteractionHand.MAIN_HAND,pos,
                    new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(-20.5,64.5,-36),
                        net.minecraft.core.Direction.SOUTH,pos,false));
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(click);
                check(click.isCanceled(),"cache does not open barrel inventory");
            }
            check(points(farmer,"coins")==balance+1,"cache pays once");
            var from=farmers.getFirst();var to=farmers.getLast();
            command("clear "+to.getScoreboardName()+" minecraft:leather_boots");
            farm.FarmRound.tick(to);
            var inv=from.getInventory();
            int index=-1;
            for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(net.minecraft.world.item.Items.LEATHER_BOOTS)){index=i;break;}
            check(index>=0,"bought boots in inventory");
            var dropped=from.drop(inv.removeItem(index,1),false);
            farm.FarmRound.tick(from);
            check(points(from,"boots")==0,"dropping removes ownership");
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                new net.minecraftforge.event.entity.player.EntityItemPickupEvent(to,dropped));
            check(points(to,"boots")==1&&dropped.isRemoved(),"teammate picks up gear with no duplication");
            System.out.println("PASS: physical gear transfer between farmers");
            night(from);
        }
        if(farmers.size()==5){
            System.out.println("Jobs paid "+tested);check(tested.size()>=9,"task coverage "+tested);
            System.out.println("PASS: personal balances, delivery, task refresh, store limits, vest");
        }
    }

    static void night(ServerPlayer p){
        command("effect clear @a[tag=farmer] minecraft:speed");
        command("clear @a[tag=farmer] minecraft:leather_boots");
        command("clear @a[tag=farmer] minecraft:leather_chestplate");
        command("scoreboard players set @a[tag=farmer] boots 0");
        command("scoreboard players set @a[tag=farmer] coins 9");
        command("scoreboard players set #event farm 2");
        command("scoreboard players set #clock farm 1");
        DuoTest.tick(2);
        check(DuoTest.score("phase")==2,"night for shopping");
        check(points(p,"coins")==9 && DuoTest.score("eventstate")==0,"missed fair deferred to night");
        buy(p,1);
        check(points(p,"coins")==9,"no remote night shopping");
        p.teleportTo(.5,64,.5);
        var vendor=server.overworld().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,p.getBoundingBox().inflate(4)).getFirst();
        var event=new net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract(p,net.minecraft.world.InteractionHand.MAIN_HAND,vendor);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
        check(event.isCanceled(),"no vanilla trading");
        var flower=new net.minecraft.world.entity.item.ItemEntity(p.level(),.5,64,.5,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.POPPY));
        var pickup=new net.minecraftforge.event.entity.player.EntityItemPickupEvent(p,flower);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(pickup);
        check(pickup.isCanceled(),"no flowers in inventory");
        var trample=new net.minecraftforge.event.level.BlockEvent.FarmlandTrampleEvent(p.level(),new BlockPos(40,63,-10),
            Blocks.FARMLAND.defaultBlockState(),2f,p);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(trample);
        check(trample.isCanceled(),"protect farmland");
        buy(p,1);buy(p,2);buy(p,3);
        check(points(p,"coins")==1 && points(p,"flash")==5 && points(p,"vest")==1 && points(p,"boots")==1,"night prices");
        check(p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
            .hasModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("farm","boots")),"boots take effect");
        command("scoreboard players set @a[tag=farmer] coins 4");
        buy(p,4);buy(p,4);buy(p,1);
        check(points(p,"coins")==1 && points(p,"flash")==8,"night charge cap");
        p.getInventory().selected=0;
        String who=p.getScoreboardName();
        command("scoreboard players set "+who+" loaded 0");
        command("execute as "+who+" run trigger power set 3");
        farm.FarmRound.tick(p); DuoTest.tick(1);
        check(points(p,"flash")==8 && points(p,"loaded")==0,"empty clip cannot shoot reserve");
        command("execute as "+who+" run trigger power set 6");
        farm.FarmRound.tick(p);DuoTest.tick(1);
        check(points(p,"refill")==30,"start reload");
        p.getInventory().selected=1;farm.FarmRound.tick(p);
        check(points(p,"refill")==0 && points(p,"loaded")==0,"cancel reload on swap");
        p.getInventory().selected=0;
        command("execute as "+who+" run trigger power set 6");
        farm.FarmRound.tick(p);DuoTest.tick(1);
        for(int i=0;i<30;i++)farm.FarmRound.tick(p);
        check(points(p,"refill")==0 && points(p,"loaded")==3 && points(p,"flash")==8,"transfer reserve without duplication");
        System.out.println("PASS: magazine, reserve, cancel, reload");
        System.out.println("PASS: night shop, immediate speed, vanilla trade and pickup blocked");
    }
}


