package farm;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid=FarmMasks.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class FarmKeys {
    static final boolean VOICE=net.minecraftforge.fml.ModList.get().isLoaded("voicechat");
    static final KeyMapping TURN=key(VOICE?"turn_voice":"turn",VOICE?GLFW.GLFW_KEY_Y:GLFW.GLFW_KEY_V);
    static final int SIZE=VOICE?GLFW.GLFW_KEY_U:GLFW.GLFW_KEY_H;
    private static final KeyMapping EAT=key("eat",GLFW.GLFW_KEY_R);
    static final KeyMapping MORPH=key(VOICE?"morph_voice":"morph",VOICE?GLFW.GLFW_KEY_K:GLFW.GLFW_KEY_G);

    private static KeyMapping key(String action,int code){
        return new KeyMapping("key.farm_masks."+action,code,"key.categories.gameplay");
    }
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){
        event.register(TURN);
        event.register(EAT);
        event.register(MORPH);
    }

    @Mod.EventBusSubscriber(modid=FarmMasks.ID,value=Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent.Post event){
            boolean turn=TURN.consumeClick(),eat=EAT.consumeClick(),morph=MORPH.consumeClick();
            if(!turn&&!eat&&!morph)return;
            var mc=Minecraft.getInstance();
            var player=mc.player;
            if(player==null||mc.screen!=null||player.isSpectator()||!FieldBook.farmMap())return;
            int phase=FieldBook.v("phase");
            if(FieldBook.v("role")==1){
                if(turn&&phase==1&&FieldBook.v("solo")==1&&FieldBook.v("mode")==2)Bestiary.send("awaken",1);
                if(eat&&(phase==1||phase==2))Bestiary.send("power",6);
                return;
            }
            if(phase!=1||FieldBook.v("role")!=2||Mask.of(player)==null)return;
            if(turn)Bestiary.send("awaken",1);
            else if(morph)Bestiary.send("morph",1);
            else Bestiary.send("eat",1);
        }
    }
}
