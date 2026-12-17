package farm;

import java.util.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.scores.ScoreHolder;

@Mod.EventBusSubscriber(modid="farm_masks")
public final class TeamTick {
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){VoiceTeams.publish(null);}
    @SubscribeEvent public static void update(TickEvent.ServerTickEvent.Post event){
        refresh(event.getServer());
    }
    public static void refresh(net.minecraft.server.MinecraftServer server){
        var board=server.getScoreboard();
        var objective=board.getObjective("farm");
        if(objective==null||board.getObjective("farm_ui")==null){VoiceTeams.publish(null);return;}
        var phase=board.getPlayerScoreInfo(ScoreHolder.forNameOnly("#phase"),objective);
        boolean lobby=phase!=null && (phase.value()==0||phase.value()==3);
        Map<UUID,Integer> teams=new HashMap<>();
        for(var p:server.getPlayerList().getPlayers()){
            var tags=p.getTags();
            int side=lobby?0:tags.contains("bound")?2:p.isSpectator()?3:tags.contains("farmer")?1:tags.contains("beast")?2:3;
            teams.put(p.getUUID(),side);
        }
        if(!teams.equals(VoiceTeams.roster))VoiceTeams.publish(teams);
    }
}
