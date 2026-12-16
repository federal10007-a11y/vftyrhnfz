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
    private static void waitAt(ServerPlayer p,int x,int z,int ticks){
        p.teleportTo(x+.5,64,z+.5);p.setShiftKeyDown(true);
        for(int i=0;i<ticks;i++)farm.FarmRound.tick(p);
        p.setShiftKeyDown(false);farm.FarmRound.tick(p);
    }
    static void buy(ServerPlayer p,int item){
        command("execute as "+p.getScoreboardName()+" run trigger farm_buy set "+item);
        farm.FarmRound.tick(p);DuoTest.tick(1);
    }
    static void run(){
        var farmers=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("farmer")).toList();
        var orders=new HashSet<Integer>();
        for(var p:farmers){
            int order=(DuoTest.score("id")+points(p,"seat"))%JOBS.length;
            check(orders.add(order),"individual jobs");
            check(points(p,"coins")==0 && points(p,"vest")==0 && points(p,"boots")==0,"no carryover");
            p.teleportTo(.5,64,.5);
            buy(p,1);check(points(p,"flash")==3,"no free purchase");
            int coins=0;
            for(int i=0;i<3;i++){
                int k=job(order,i);
                var j=JOBS[k];
                check(server.overworld().getBlockState(new BlockPos(j.x(),63,j.z())).is(Blocks.HONEYCOMB_BLOCK),"mat "+k);
                waitAt(p,j.x(),j.z(),j.work()-1);
                check(points(p,"coins")==coins,"interrupted job");
                waitAt(p,j.x(),j.z(),j.work());
                if(j.deliver()){
                    check(points(p,"coins")==coins,"needs delivery");
                    waitAt(p,0,0,20);
                }
                coins+=j.reward();
                check(points(p,"coins")==coins,"payout "+j.name());
                waitAt(p,j.x(),j.z(),j.work()+1);
                check(points(p,"coins")==coins,"no repeated payout");
                tested.add(k);
            }
            p.teleportTo(10,64,16);buy(p,2);
            check(points(p,"coins")==coins,"remote purchase denied");
            p.teleportTo(.5,64,.5);buy(p,2);buy(p,2);buy(p,3);buy(p,1);
            check(points(p,"coins")==coins-8 && points(p,"vest")==1 && points(p,"boots")==1 && points(p,"flash")==4,"three purchases and no duplicate");
            command("execute as "+p.getScoreboardName()+" at @s run function farm:caught");
            check(points(p,"vest")==0 && points(p,"safe")==40,"vest consumed");
        }
        if(farmers.size()==2) night(farmers.getFirst());
        if(farmers.size()==5){
            check(tested.size()==9,"all tasks "+tested);
            System.out.println("PASS: nine jobs, personal balances, delivery, store limits, vest");
        }
    }

    static void night(ServerPlayer p){
        command("effect clear @a[tag=farmer] minecraft:speed");
        command("scoreboard players set @a[tag=farmer] boots 0");
        command("scoreboard players set @a[tag=farmer] coins 9");
        command("scoreboard players set #clock farm 1");
        DuoTest.tick(2);
        check(DuoTest.score("phase")==2,"night for shopping");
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
        buy(p,1);buy(p,2);buy(p,3);
        check(points(p,"coins")==1 && points(p,"flash")==5 && points(p,"vest")==1 && points(p,"boots")==1,"night prices");
        check(p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED),"boots take effect");
        check(p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED).getDuration()==-1,"night speed lasts");
        command("scoreboard players set @a[tag=farmer] coins 4");
        buy(p,1);buy(p,1);buy(p,1);buy(p,1);
        check(points(p,"coins")==1 && points(p,"flash")==8,"night charge cap");
        System.out.println("PASS: night shop, immediate speed, vanilla trade and pickup blocked");
    }
}
