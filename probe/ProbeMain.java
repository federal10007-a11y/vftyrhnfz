package farmcheck.mixin;

import farmcheck.ForgeCheck;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only part of the isolated headless test. Stop before window creation.
@Mixin(Main.class)
abstract class ProbeMain {
    @Inject(method="main", at=@At("HEAD"), cancellable=true, remap=false)
    private static void runChecks(String[] args, CallbackInfo callback) {
        callback.cancel();
        ForgeCheck.runChecks();
    }
}
