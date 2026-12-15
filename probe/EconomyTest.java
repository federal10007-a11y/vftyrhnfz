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
        if(farmers.size()==5){
            check(tested.size()==9,"all tasks "+tested);
            System.out.println("PASS: nine jobs, personal balances, delivery, store limits, vest");
        }
    }
}
