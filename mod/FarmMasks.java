package farm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(FarmMasks.ID)
public final class FarmMasks {
    public static final String ID = "farm_masks";
    private static String label;

    public FarmMasks(FMLJavaModLoadingContext context) {
        var metadata = context.getContainer().getModInfo();
        label = metadata.getDisplayName() + " " + metadata.getVersion();
        System.getLogger(ID).log(System.Logger.Level.INFO, label + " loaded (Forge)");
    }

    @Mod.EventBusSubscriber(modid=ID, value=Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void menuStatus(ScreenEvent.Render.Post event) {
            if (!(event.getScreen() instanceof TitleScreen)) return;
            var graphics = event.getGuiGraphics();
            var font = Minecraft.getInstance().font;
            graphics.fill(5, 5, 22 + font.width(label), 21, 0xC0101D1D);
            graphics.fill(10, 11, 14, 15, 0xFF91F5AC);
            graphics.drawString(font, label, 18, 9, 0xFFF7F5E9);
        }
    }
}
