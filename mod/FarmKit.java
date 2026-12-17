package farm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import static farm.FarmRound.*;

final class FarmKit {
    static final ResourceLocation PACE=ResourceLocation.fromNamespaceAndPath("farm","boots");
    private static final int[] KINDS={1,2,4,5};
    static String key(int k) {
        return switch(k){case 1->"vest";case 2->"boots";case 4->"rope";case 5->"medkit";default->throw new IllegalArgumentException();};
    }
    static ItemStack create(int k,int round) {
        var stack=new ItemStack(switch(k){
            case 1->Items.LEATHER_CHESTPLATE;case 2->Items.LEATHER_BOOTS;case 4->Items.LEAD;case 5->Items.PAPER;
            default->throw new IllegalArgumentException();
        });
        var tag=new CompoundTag();tag.putInt("farm_kit",k);tag.putInt("farm_round",round);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME,Component.literal(ITEMS[k]));
        stack.set(DataComponents.MAX_STACK_SIZE,1);
        return stack;
    }
    static int kind(ItemStack stack) {
        var data=stack.get(DataComponents.CUSTOM_DATA);
        if(data==null)return 0;
        int k=data.copyTag().getInt("farm_kit");
        return k==1||k==2||k==4||k==5?k:0;
    }
    private static boolean current(ItemStack stack,int round) {
        return stack.get(DataComponents.CUSTOM_DATA).copyTag().getInt("farm_round")==round;
    }
    static boolean active(ServerPlayer p) {
        int phase=global(p,"phase");
        return (phase==1||phase==2)&&p.getTags().contains("farmer")&&!p.isSpectator();
    }
    static boolean accept(ServerPlayer p,ItemStack stack,int kind) {
        return active(p)&&!p.getTags().contains("sheltered")&&current(stack,global(p,"id"))&&score(p,key(kind))==0;
    }
    static boolean consume(ServerPlayer p,int kind) {
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++) {
            var stack=inv.getItem(i);
            if(kind(stack)==kind&&current(stack,global(p,"id"))){
                inv.removeItem(i,1);
                set(p,key(kind),kind==5?2:0);
                return true;
            }
        }
        return false;
    }
    static void sync(ServerPlayer p) {
        var inv=p.getInventory();boolean active=active(p);int round=global(p,"id");
        boolean[] owned=new boolean[6];
        for(int i=0;i<inv.getContainerSize();i++){
            var stack=inv.getItem(i);int kind=kind(stack);
            if(kind==0)continue;
            if(!active||!current(stack,round))inv.removeItem(i,stack.getCount());
            else owned[kind]=true;
        }
        for(int k:KINDS)if(k!=5||score(p,"medkit")!=2)set(p,key(k),owned[k]?1:0);
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        if(active&&owned[2]&&global(p,"phase")==2){
            if(!speed.hasModifier(PACE))speed.addTransientModifier(new AttributeModifier(PACE,.2,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }else if(speed.hasModifier(PACE))speed.removeModifier(PACE);
    }
}
