package farmcheck;
import farm.*;
import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.api.packets.*;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.*;

public class VoiceTest {
    static <T> T fake(Class<T> type,BiFunction<String,Object[],Object> f){
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(v,m,a)->f.apply(m.getName(),a)));
    }
    static VoicechatConnection connection(UUID id){
        return fake(VoicechatConnection.class,(m,a)->switch(m){
            case "getPlayer" -> fake(ServerPlayer.class,(method,args)->id);
            case "isConnected" -> true;
            case "isDisabled" -> false;
            default -> null;
        });
    }
    public static void main(String[] args){
        var plugin=new FarmVoice();
        var received=new ArrayList<UUID>();
        var api=fake(VoicechatServerApi.class,(m,a)->{
            if(m.equals("getConnectionOf"))return connection((UUID)a[0]);
            if(m.equals("sendStaticSoundPacketTo"))received.add(((VoicechatConnection)a[0]).getPlayer().getUuid());
            return null;
        });
        var ids=new ArrayList<UUID>();
        for(int i=0;i<7;i++)ids.add(UUID.randomUUID());
        int total=0;
        for(int[] roles:new int[][]{{0,0,0,0,0,0,0},{1,1,1,1,1,2,2},{3,1,3,1,1,2,2},{1,2,3,3,1,2,1}}){
            Map<UUID,Integer> map=new HashMap<>();
            for(int i=0;i<7;i++)map.put(ids.get(i),roles[i]);
            VoiceTeams.publish(map);
            for(UUID sender:ids){
                received.clear();
                boolean[] cancel={false};
                var e=fake(MicrophonePacketEvent.class,(m,a)->switch(m){
                    case "getSenderConnection" -> connection(sender);
                    case "isCancelled" -> cancel[0];
                    case "cancel" -> cancel[0]=true;
                    case "getVoicechat" -> api;
                    case "getPacket" -> fake(MicrophonePacket.class,(method,args2)->fake(StaticSoundPacket.class,(k,v)->null));
                    default -> null;
                });
                plugin.route(e);
                if(!cancel[0])throw new AssertionError("default voice leaked");
                for(var listener:ids){
                    if(received.contains(listener)!=(!listener.equals(sender)&&map.get(listener).equals(map.get(sender))))
                        throw new AssertionError("wrong recipients");
                    total++;
                }
                VoiceTeams.publish(null);cancel[0]=false;plugin.route(e);
                if(cancel[0])throw new AssertionError("outside farm");
                VoiceTeams.publish(map);
            }
        }
        System.out.println("PASS: Simple Voice Chat API, "+total+" simulated sender/receiver pairs, normal voice outside world");
    }
}
