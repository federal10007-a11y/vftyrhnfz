package farm.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import farm.Mask;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
abstract class AnimalRenderer {
    @Unique private final Map<Player, WeakReference<Animal>> farmModels = new WeakHashMap<>();

    // EntityRenderDispatcher.render handles both other players and the local F5 camera.
    @Inject(method="render", at=@At("HEAD"), cancellable=true, remap=false)
    private void farmRender(Entity entity, double x, double y, double z, float yaw, float partialTick,
                            PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo callback) {
        if(farm.Stage.render(entity,x,y,z,partialTick,stack,buffers,light)){callback.cancel();return;}
        if (!(entity instanceof Player player)) return;
        Mask mask = Mask.of(player);
        if (mask == null || player.isSpectator()) {
            farmModels.remove(player);
            return;
        }
        var cached = farmModels.get(player);
        Animal previous = cached == null ? null : cached.get();
        Animal animal = mask.modelFor(player,previous);
        if (animal == null) return;
        if (animal != previous) farmModels.put(player,new WeakReference<>(animal));
        ((EntityRenderDispatcher)(Object)this).render(animal,x,y,z,yaw,partialTick,stack,buffers,light);
        callback.cancel();
    }
}
