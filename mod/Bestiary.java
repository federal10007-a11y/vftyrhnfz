package farm;

import static farm.FieldBook.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(value=Dist.CLIENT,modid="farm_masks")
public final class Bestiary extends Screen {
    static final String[] N={"Случайный","Мимик","Обжора","Спринтер","Здоровяк","Мираж","Случайный"};
    static final String[] DAY={"","Ложный след","Бонус за 3-ю еду","Испуг","Стереть следы","Исчезнуть • 2 еды"};
    static final String[] NIGHT={"","Бегущая копия","Съесть • +4 ♥","Рывок","Бросить сено","Исчезнуть • 3 с"};
    static final String[] DETAIL={"","Смена бесплатно раз в 30 с","Каждая третья жертва даёт +1","Пугает стадо и ускоряется","Убирает следы в радиусе 4 м","Оставляет копию зверя на 2 с"};
    static final String[] LORE={"","Двойник отвлекает на 8 с","Побудь у животного 1,5 с","Рывок вперёд до 7 м","F у тюка • Q замедляет врага","Касание прерывает эффект"};
    static final int[] TINT={PAPER,SUN,ROSE,0xffffda68,MINT,0xffd0a6ff};
    int focus=1;
    public Bestiary(){super(Component.literal("Пять монстров"));focus=Math.clamp(v("wish"),1,5);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){if(!farmMap()||v("phase")!=0)onClose();}
    static void send(String key,int val){
        var p=Minecraft.getInstance().player;
        if(p!=null)p.connection.sendCommand("trigger "+key+" set "+val);
    }
    void choose(int id){if(v("phase")==0)send("pick",id);onClose();}
    @Override protected void init(){
        int y=height/2-62;
        for(int i=1;i<=5;i++){
            int id=i;
            addRenderableWidget(new PriceButton(width/2-150,y+24*(i-1),86,N[i],b->focus=id));
        }
        addRenderableWidget(new PriceButton(width/2-150,y+125,86,"Случайный",b->choose(6)));
        addRenderableWidget(new PriceButton(width/2-54,y+125,203,"Выбрать класс",b->choose(focus)));
    }
    static void icon(GuiGraphics g,int id,int x,int y,int size){
        var texture=ResourceLocation.fromNamespaceAndPath("farm_masks","textures/"+Stage.names[id]+"_card.png");
        g.blit(texture,x,y,0f,0f,size,size,size,size);
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float t){}
    @Override public void render(GuiGraphics g,int mx,int my,float t){
        int x=width/2-56,y=height/2-63,id=focus,c=TINT[id];
        g.fill(0,0,width,height,0xb50c1020);
        tile(g,width/2-156,y-25,312,180,c);
        label(g,"ПЯТЬ МОНСТРОВ    /    Если тебе выпадет роль монстра",width/2-148,y-16,PAPER,294);
        g.fill(x,y,x+205,y+120,0xff202438);
        icon(g,id,x-2,y+5,93);
        label(g,N[id],x+91,y+6,c,107);
        label(g,"ДЕНЬ",x+91,y+23,SUN,100);
        label(g,(id==2?"":"Q  ")+DAY[id],x+91,y+35,PAPER,110);
        label(g,"НОЧЬ",x+91,y+54,ICE,100);
        label(g,"Q  "+NIGHT[id],x+91,y+66,PAPER,110);
        label(g,DETAIL[id],x+7,y+93,SUN,193);
        label(g,LORE[id],x+7,y+105,ICE,193);
        g.fill(x-7,y+3+24*(id-1),x-4,y+21+24*(id-1),c);
        super.render(g,mx,my,t);
    }
    static String talent(boolean day){
        int id=Math.clamp(v("breed"),0,5);
        if(v("hidden")>0)return "Скрыт • "+((v("hidden")+19)/20)+" с";
        if(day && id==2)return "Бонус • "+v("meals")+"/3";
        if(!day && v("feast")>0)return "Ешь • оставайся рядом";
        if(!day && id==4 && v("hay")==0)return "F • взять сено у тюка";
        return "Q • "+(day?DAY:NIGHT)[id]+(v("skillcd")>0?"  "+((v("skillcd")+19)/20)+" с":"");
    }
    @SubscribeEvent public static void key(InputEvent.Key e){
        Minecraft mc=Minecraft.getInstance();
        if(e.getAction()!=GLFW.GLFW_PRESS || mc.screen!=null || mc.player==null || !farmMap() || mc.player.isSpectator())return;
        if(e.getKey()==GLFW.GLFW_KEY_C && v("online")==7 && v("role")>0){send("power",7);return;}
        if(e.getKey()==GLFW.GLFW_KEY_J && v("role")==1 && v("phase")==2){send("power",8);return;}
        if(e.getKey()==GLFW.GLFW_KEY_X && v("role")>0){
            if(v("phase")==2)send("coverkey",1);
            else if(v("phase")==1)mc.player.displayClientMessage(Component.literal("Укрытия откроются ночью"),true);
            return;
        }
        if(e.getKey()==FarmKeys.SIZE){FieldBook.toggleSize();return;}
        if(e.getKey()==GLFW.GLFW_KEY_B && v("phase")==0){mc.setScreen(new Bestiary());return;}
        if(v("role")!=2 || (v("phase")!=1&&v("phase")!=2))return;
        if(e.getKey()==GLFW.GLFW_KEY_Q)send("power",1);
        if(e.getKey()==GLFW.GLFW_KEY_F && v("phase")==2 && v("breed")==4)send("power",2);
    }
    @SubscribeEvent public static void mouse(InputEvent.MouseButton.Pre e){
        Minecraft mc=Minecraft.getInstance();
        if(e.getAction()!=GLFW.GLFW_PRESS||mc.screen!=null||mc.player==null||!mc.mouseHandler.isMouseGrabbed()
            || !farmMap() || mc.player.isSpectator() || (v("phase")!=1&&v("phase")!=2))return;
        boolean right=e.getButton()==1;
        if(!right&&e.getButton()!=0)return;
        if(v("role")==1){
            if(right&&v("phase")==2&&(v("hiding")>0||v("spot")>0&&mc.player.getMainHandItem().isEmpty())){
                e.setCanceled(true);send("coverkey",1);return;
            }
            if(v("hiding")>0){e.setCanceled(true);return;}
            if(right&&mc.crosshairPickEntity instanceof net.minecraft.world.entity.npc.Villager vendor){
                if(v("parcel")!=0&&vendor.getName().getString().equals("Марта"))send("farm_job",200000);
                return;
            }
            if(right&&v("phase")==1&&mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
                && mc.level.getBlockState(hit.getBlockPos()).is(net.minecraft.world.level.block.Blocks.BARREL))return;
            if(!FarmRules.gear(mc.player.getMainHandItem())){
                e.setCanceled(true);
                if(right&&v("phase")==1&&mc.player.getMainHandItem().isEmpty())WorkTable.open();
                return;
            }
            e.setCanceled(true);
            if(right||v("phase")==1)send("power",right?3:4);
        }else if(v("role")==2){
            e.setCanceled(true);
            if(right)send("power",1);
            else if(v("phase")==1)send("eat",1);
            else send("power",5);
        }
    }
}
