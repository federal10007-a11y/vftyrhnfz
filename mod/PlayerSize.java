package farm.mixin;

import farm.Mask;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerSize {
    // Player.getDefaultDimensions(Pose) in 1.21.1
    @Inject(method=Targets.DIMENSIONS, at=@At("HEAD"), cancellable=true, remap=false)
    private void farmDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> result) {
        Player player = (Player)(Object)this;
        Mask mask = Mask.of(player);
        if (mask != null) {
            // LivingEntity applies generic.scale after this hook.
            result.setReturnValue(mask.type.getDimensions().scale(1f / player.getScale()));
        }
    }
}
