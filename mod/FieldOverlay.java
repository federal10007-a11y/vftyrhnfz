package farm.mixin;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class FieldOverlay {
    @Inject(method="render",at=@At("TAIL"),remap=false)
    private void drawFieldBook(GuiGraphics g,DeltaTracker delta,CallbackInfo ci){
        farm.FieldBook.render(g);
    }
}
