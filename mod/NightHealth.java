package farm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="farm_masks")
public final class NightHealth {
    static final ResourceLocation HEALTH=ResourceLocation.fromNamespaceAndPath("farm","vitality");
    static final ResourceLocation PACE=ResourceLocation.fromNamespaceAndPath("farm","pace");

    @SubscribeEvent
    public static void removeEaten(LivingEvent.LivingTickEvent event) {
        if(event.getEntity() instanceof Animal a && !a.level().isClientSide && a.getTags().contains("farm_vanish")){
            a.discard();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void sync(TickEvent.PlayerTickEvent.Post event) {
        var p=event.player;
        var mask=Mask.of(p);
        if(mask!=null && p.isSprinting()) p.setSprinting(false);
        if(p instanceof ServerPlayer player) update(player);
    }

    public static void update(ServerPlayer p) {
        FarmRound.tick(p);
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        var mask=Mask.of(p);
        var old=speed.getModifier(PACE);
        double delta=mask==null?0:mask.walkSpeed()-speed.getBaseValue();
        if(old!=null && (mask==null || old.amount()!=delta)) speed.removeModifier(PACE);
        if(mask!=null && !speed.hasModifier(PACE))
            speed.addTransientModifier(new AttributeModifier(PACE,delta,AttributeModifier.Operation.ADD_VALUE));

        var health=p.getAttribute(Attributes.MAX_HEALTH);
        if(!Mask.night(p) && !p.getTags().contains("farm_hp")){
            if(health.hasModifier(HEALTH)) health.removeModifier(HEALTH);
            return;
        }
        var board=p.getScoreboard();
        var max=board.getObjective("hpmax");
        var hp=board.getObjective("lives");
        if(max==null || hp==null) return;
        var cap=board.getPlayerScoreInfo(p,max);
        var current=board.getPlayerScoreInfo(p,hp);
        if(cap==null || current==null || cap.value()<10 || cap.value()>28 || current.value()<1) return;
        var modifier=health.getModifier(HEALTH);
        int adjustment=cap.value()-20;
        if(modifier!=null && modifier.amount()!=adjustment) health.removeModifier(HEALTH);
        if(adjustment!=0 && !health.hasModifier(HEALTH))
            health.addTransientModifier(new AttributeModifier(HEALTH,adjustment,AttributeModifier.Operation.ADD_VALUE));
        if(p.getHealth()!=current.value() && p.isAlive()) p.setHealth(current.value());
    }
}
