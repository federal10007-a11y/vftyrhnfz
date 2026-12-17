package farm;

import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;

/** Only Simple Voice Chat instantiates this optional plugin. */
@ForgeVoicechatPlugin
public final class FarmVoice implements VoicechatPlugin {
    public String getPluginId(){return "farm_masks";}
    public void registerEvents(EventRegistration events){
        events.registerEvent(MicrophonePacketEvent.class,this::route);
        events.registerEvent(NameTagIconRenderEvent.class,e->{if(VoiceTeams.inRound)e.cancel();});
    }
    public void route(MicrophonePacketEvent event){
        var teams=VoiceTeams.roster;
        if(teams==null||event.isCancelled()||!event.cancel())return;
        var sender=event.getSenderConnection();
        if(sender==null||sender.isDisabled()||!sender.isConnected())return;
        var id=sender.getPlayer().getUuid();
        var side=teams.get(id);
        if(side==null)return;
        var api=event.getVoicechat();
        var packet=event.getPacket().toStaticSoundPacket();
        for(var entry:teams.entrySet()){
            if(!side.equals(entry.getValue())||id.equals(entry.getKey()))continue;
            var receiver=api.getConnectionOf(entry.getKey());
            if(receiver!=null&&receiver.isConnected()&&!receiver.isDisabled()&&VoiceTeams.roster==teams)
                api.sendStaticSoundPacketTo(receiver,packet);
        }
    }
}
