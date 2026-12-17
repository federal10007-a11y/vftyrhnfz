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
    static final KeyMapping SIZE=key("size",VOICE?GLFW.GLFW_KEY_U:GLFW.GLFW_KEY_H);
    static final KeyMapping EAT=key("eat",GLFW.GLFW_KEY_R);
    static final KeyMapping MORPH=key(VOICE?"morph_voice":"morph",VOICE?GLFW.GLFW_KEY_K:GLFW.GLFW_KEY_G);
    static final KeyMapping TALENT=key("talent",GLFW.GLFW_KEY_Q);
    static final KeyMapping HAY=key("hay",GLFW.GLFW_KEY_F);
    static final KeyMapping COVER=key("cover",GLFW.GLFW_KEY_X);
    static final KeyMapping CAPTURE=key("capture",GLFW.GLFW_KEY_C);
    static final KeyMapping HEAL=key("heal",GLFW.GLFW_KEY_J);
    static final KeyMapping CLASS=key("class",GLFW.GLFW_KEY_B);
    private static final KeyMapping[] ALL={TURN,SIZE,EAT,MORPH,TALENT,HAY,COVER,CAPTURE,HEAL,CLASS};

    private static KeyMapping key(String action,int code){
        return new KeyMapping("key.farm_masks."+action,net.minecraftforge.client.settings.KeyConflictContext.IN_GAME,com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(code),"key.categories.farm_masks");
    }
    static String label(KeyMapping key){return key.getTranslatedKeyMessage().getString();}
    static String use(){return label(Minecraft.getInstance().options.keyUse);}
    static String attack(){return label(Minecraft.getInstance().options.keyAttack);}
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){
        for(var key:ALL)event.register(key);
    }
    @Mod.EventBusSubscriber(modid=FarmMasks.ID,value=Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent.Post event){
            boolean[] pressed=new boolean[ALL.length];
            for(int i=0;i<ALL.length;i++){
                pressed[i]=ALL[i].consumeClick();
                while(ALL[i].consumeClick()){}
            }
            var mc=Minecraft.getInstance();
            if(mc.player==null||mc.screen!=null||mc.player.isSpectator()||!FieldBook.farmMap())return;
            int phase=FieldBook.v("phase"),role=FieldBook.v("role");
            if(pressed[1])FieldBook.toggleSize();
            if(phase==0){
                if(pressed[9])mc.setScreen(new Bestiary());
                return;
            }
            if(phase!=1&&phase!=2||role==0)return;
            if(pressed[6]){
                if(phase==2)Bestiary.send("coverkey",1);
                else mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Укрытия откроются ночью"),true);
            }
            if(pressed[7]&&FieldBook.v("online")==7){Bestiary.send("power",7);return;}
            if(role==1){
                if(pressed[8]&&phase==2)Bestiary.send("power",8);
                else if(pressed[2])Bestiary.send("power",6);
                if(pressed[0]&&phase==1&&FieldBook.v("solo")==1&&FieldBook.v("mode")==2)Bestiary.send("awaken",1);
            }else{
                if(pressed[4])Bestiary.send("power",1);
                else if(pressed[5]&&phase==2&&FieldBook.v("breed")==4)Bestiary.send("power",2);
                if(phase!=1||Mask.of(mc.player)==null)return;
                if(pressed[0])Bestiary.send("awaken",1);
                else if(pressed[3])Bestiary.send("morph",1);
                else if(pressed[2])Bestiary.send("eat",1);
            }
        }
    }
}
