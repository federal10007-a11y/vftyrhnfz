package farm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import farm.Mask;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class HideHands {
    // ItemInHandRenderer.renderHandsWithItems
    @Inject(method="renderHandsWithItems", at=@At("HEAD"), cancellable=true, remap=false)
    private void farmHands(float partialTick, PoseStack stack, MultiBufferSource.BufferSource buffers,
                           LocalPlayer player, int light, CallbackInfo callback) {
        if (Mask.of(player) != null || Mask.night(player)) {
            farm.Stage.paws(player,partialTick,stack,buffers,light);
            buffers.endBatch();
            callback.cancel();
        } else if (farm.Stage.hands(player,partialTick,stack,buffers,light)) {
            // Cancelling skips vanilla's endBatch while the hand projection is active.
            buffers.endBatch();
            callback.cancel();
        }
    }
}
