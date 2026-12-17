package farmcheck;

import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;

final class VoiceDiscovery {
    static void verify(){
        var plugins=CommonCompatibilityManager.INSTANCE.loadPlugins();
        if(plugins.stream().noneMatch(p->p instanceof farm.FarmVoice && "farm_masks".equals(p.getPluginId())))
            throw new AssertionError("Simple Voice Chat did not discover FarmVoice");
        System.out.println("PASS: Simple Voice Chat discovered FarmVoice in Forge");
    }
}
