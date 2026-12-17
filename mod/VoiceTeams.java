package farm;

import java.util.Map;
import java.util.UUID;

/** An immutable snapshot shared by the game loop and the audio thread. */
public final class VoiceTeams {
    public static volatile Map<UUID,Integer> roster;
    public static volatile boolean inRound;
    public static void publish(Map<UUID,Integer> next){
        roster=next==null?null:Map.copyOf(next);
    }
}
