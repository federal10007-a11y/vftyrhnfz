package farm;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="farm_masks")
public final class FarmRules {
    public static boolean gear(net.minecraft.world.item.ItemStack stack){
        var model=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
        return stack.is(net.minecraft.world.item.Items.STICK)&&model!=null&&model.value()==604017;
    }
    @SubscribeEvent public static void keep(net.minecraftforge.event.entity.item.ItemTossEvent e){
        var p=e.getPlayer();
        if(!onFarm(p)||!gear(e.getEntity().getItem()))return;
        e.setCanceled(true);
        if(!p.level().isClientSide)p.getInventory().add(e.getEntity().getItem().copy());
    }
    private static boolean onFarm(Entity e){
        return e.level().getScoreboard().getObjective(FarmRound.UI)!=null;
    }
    private static void vendor(PlayerInteractEvent e,Entity target){
        if(!target.level().isClientSide && target instanceof Villager &&
           target.getTags().contains("farm_vendor") && onFarm(target)){
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
        }
    }
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract e){vendor(e,e.getTarget());}
    @SubscribeEvent public static void precise(PlayerInteractEvent.EntityInteractSpecific e){vendor(e,e.getTarget());}
    @SubscribeEvent public static void decor(PlayerInteractEvent.RightClickBlock e){
        if(!onFarm(e.getEntity()))return;
        var level=e.getLevel();
        var state=level.getBlockState(e.getPos());
        if(state.getMenuProvider(level,e.getPos())!=null ||
           state.getBlock() instanceof net.minecraft.world.level.block.FlowerPotBlock){
            e.setCancellationResult(InteractionResult.FAIL);
            e.setCanceled(true);
        }
    }
    @SubscribeEvent public static void pickup(EntityItemPickupEvent e){
        if(onFarm(e.getEntity()))e.setCanceled(true);
    }
}
