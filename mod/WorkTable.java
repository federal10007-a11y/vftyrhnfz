package farm;

import static farm.FarmRound.*;
import static farm.FieldBook.*;
import static farm.Chores.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

public final class WorkTable extends Screen {
    static final Item[] FOOD={Items.CARROT,Items.POTATO,Items.BEETROOT};
    static final int PANEL=0xff263c40, WELL=0xff12262e, PINE=0xff35544b;
    final int slot,id,seed,round,batch,jobId;
    int x,y,drag=-1,dy,pending=-1,age,wrong;
    WorkTable(int i,int k){
        super(Component.literal(JOBS[k].name()));slot=i;jobId=k;id=kind(k);
        round=v("round");batch=v("batch");seed=seed(v("order"),k,round+batch);
    }
    static boolean near(int k){
        var j=JOBS[k];
        return Minecraft.getInstance().player.distanceToSqr(j.x()+.5,64,j.z()+.5)<=10.24;
    }
    static boolean open(){
        for(int i=0;i<3;i++){
            int k=job(v("order"),i);
            if(((v("done")|v("parcel"))&(1<<i))==0&&near(k)){
                Minecraft.getInstance().setScreen(new WorkTable(i,k));return true;
            }
        }
        return false;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){x=width/2-145;y=height/2-95;}
    int state(){return v("job"+slot);}
    @Override public void tick(){
        if(minecraft.player==null || v("phase")!=1 || v("role")!=1 || v("round")!=round || v("batch")!=batch ||
           ((v("done")|v("parcel"))&(1<<slot))!=0 || !near(jobId) ||
           !minecraft.player.getMainHandItem().isEmpty()){onClose();return;}
        if(wrong>0)wrong--;
        if(state()!=pending||++age>=10)pending=-1;
    }
    void submit(int i){
        int s=state();
        if(pending==s)return;
        if(advance(id,seed,s,i)==s){wrong=9;return;}
        pending=s;age=0;wrong=0;
        Bestiary.send("farm_job",message(slot,s,i)+262144*batch);
    }
    int cells(){return switch(id){case 0,3,5->3;case 1->2;case 2->6;case 8->4;default->12;};}
    int cx(int i){return switch(id){
        case 0,3,8 -> i==3?216:34+i*47;
        case 1 -> 75+58*i;
        case 2 -> 81+42*(i%3);
        case 5 -> 62+83*i;
        default -> 43+i%4*50;
    };}
    int cy(int i){return switch(id){
        case 0,3,5,8->103;case 1->83;case 2->85+38*(i/3);default->72+i/4*33;
    };}
    int cellAt(double mx,double my){
        for(int i=0;i<cells();i++)if(Math.abs(mx-x-cx(i))<=(cells()==12?20:19)&&Math.abs(my-y-cy(i))<=(cells()==12?14:18))return i;
        return -1;
    }
    boolean gone(int i,int s){
        return switch(id){case 0,2,4,6,7->(s&(1<<i))!=0;case 8->i==3?s%2==0:i<s/2+s%2;default->false;};
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return false;
        int i=cellAt(mx,my);
        if(id==8 && state()%2==1 && Math.abs(mx-x-216)<40 && Math.abs(my-y-103)<42){submit(3);return true;}
        if(i<0||gone(i,state()))return true;
        if(id==0||id==1||id==3||id==8&&i!=3){drag=i;dy=(int)my;}
        else submit(i);
        return true;
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(id==2 && button==0){int i=cellAt(mx,my);if(i>=0&&!gone(i,state()))submit(i);}
        return true;
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(button!=0||drag<0)return false;
        if(id==1?my-dy>=27&&Math.abs(mx-x-cx(drag))<38:Math.abs(mx-x-216)<42&&Math.abs(my-y-103)<43)submit(drag);
        else wrong=9;
        drag=-1;return true;
    }
    void rect(GuiGraphics g,int a,int b,int w,int h,int color){g.fill(x+a,y+b,x+a+w,y+b+h,color);}
    void txt(GuiGraphics g,String s,int a,int b,int color,int w){label(g,s,x+a,y+b,color,w);}
    void icon(GuiGraphics g,Item item,int a,int b,float size){
        var stack=new ItemStack(item);
        g.pose().pushPose();g.pose().translate(x+a-size/2,y+b-size/2,0);
        g.pose().scale(size/16,size/16,1);g.renderItem(stack,0,0);g.pose().popPose();
    }
    Item piece(int i){
        return switch(id){
            case 0->jobId==9?Items.BARREL:Items.HAY_BLOCK;case 1->Items.SMOOTH_QUARTZ;
            case 2->Items.WHITE_WOOL;case 3->FOOD[i];
            case 4->cell(seed,i)<4?Items.EGG:cell(seed,i)%2==0?Items.FEATHER:Items.WHEAT_SEEDS;
            case 6->cell(seed,i)<4?Items.WHEAT:Items.SHORT_GRASS;
            case 7->FOOD[cell(seed,i)%3];
            default->Items.SPRUCE_LOG;
        };
    }
    void animal(GuiGraphics g,int a,int b,boolean pig){
        int skin=pig?0xffef9490:0xffc7a391;
        rect(g,a-20,b-19,40,37,skin);
        rect(g,a-21,b-22,10,8,skin);rect(g,a+11,b-22,10,8,skin);
        for(int s:new int[]{-1,1}){rect(g,a+12*s-3,b-8,6,6,PAPER);rect(g,a+12*s-2,b-8,4,5,WELL);}
        rect(g,a-10,b,20,12,pig?0xffc25a61:0xff926258);
        rect(g,a-6,b+4,3,5,WELL);rect(g,a+3,b+4,3,5,WELL);
    }
    @Override public void renderBackground(GuiGraphics g,int a,int b,float t){}
    @Override public void render(GuiGraphics g,int mx,int my,float t){
        int s=state(),step=progress(id,seed,s),total=total(id),hover=cellAt(mx,my);
        g.fill(0,0,width,height,0x990c161b);
        tile(g,x,y,290,190,wrong>0?ROSE:SUN);
        txt(g,getTitle().getString(),14,12,PAPER,180);
        txt(g,"+"+JOBS[jobId].reward()+" мон.",230,12,SUN,54);
        String instruction=id==8?(s%2==0?"Зажми ЛКМ и перетащи светлое полено на пень":"Щёлкни ЛКМ по полену на пне"):jobId==9?"Перетащи три ящика на поддон":jobId==10?"Поверни три детали инструментов вверх":HELP[id];
        txt(g,instruction,14,31,wrong>0?ROSE:ICE,263);
        rect(g,9,47,272,112,PANEL);
        if(id==0||id==3||id==8){
            rect(g,177,62,78,82,drag>=0?PINE:WELL);
            if(id==0){
                rect(g,185,121,63,8,0xff95623d);
                rect(g,193,129,10,9,INK);rect(g,230,129,10,9,INK);
                for(int j=0;j<step;j++)icon(g,piece(0),202+j%2*28,108-j/2*25,28);
                txt(g,jobId==9?"ПОДДОН":"КУЗОВ",200,68,SUN,46);
            }else if(id==3){
                animal(g,216,113,true);icon(g,FOOD[food(seed,step)],216,77,23);
            }else{
                icon(g,Items.OAK_LOG,216,127,34);
                txt(g,s%2==1?"ЛКМ":"ПЕНЬ",194,67,SUN,47);
            }
        }else if(id==1){
            for(int i=0;i<2;i++){
                rect(g,cx(i)-3,75,6,67,WELL);
                txt(g,"↓",cx(i)-4,134,SUN,12);
            }
            icon(g,Items.BUCKET,216,101,44);bar(g,x+193,y+134,46,step,total,ICE);
        }else if(id==2){
            rect(g,61,72,125,62,0xff987463);
            for(int i:new int[]{71,157})rect(g,i,134,14,14,WELL);
            animal(g,209,95,false);
        }else if(cells()==12){
            if(id==7)for(int j=0;j<4;j++){
                icon(g,FOOD[food(seed,j)],247,65+24*j,20);
                if(j<step)rect(g,232,64+j*24,30,3,MINT);
                if(j==step)txt(g,"→",218,61+j*24,SUN,14);
            }
            else icon(g,id==4?Items.EGG:Items.WHEAT,245,101,36);
        }
        for(int i=0;i<cells();i++){
            int a=cx(i),b=cy(i);
            if(gone(i,s)||i==drag)continue;
            boolean bright=hover==i||id==8&&i==s/2&&s%2==0;
            if(id==5){
                int turn=angle(seed,s,i);
                rect(g,a-19,b-19,38,38,turn==0?PINE:bright?0xff966535:WELL);
                rect(g,a-17,b-17,34,34,turn==0?0xff427f60:0xff563e35);
                for(int j=-1;j<=1;j++){
                    rect(g,a+11*j-3,b-23,6,5,SUN);rect(g,a+11*j-3,b+18,6,5,SUN);
                    rect(g,a-23,b+11*j-3,5,6,SUN);rect(g,a+18,b+11*j-3,5,6,SUN);
                }
                rect(g,a-3,b-3,6,6,PAPER);
                rect(g,a-2+new int[]{0,9,0,-9}[turn],b-2+new int[]{-9,0,9,0}[turn],4,4,turn==0?MINT:SUN);
                txt(g,"↑",a-4,61,turn==0?MINT:SUN,12);
            }else{
                int h=cells()==12?14:17;
                rect(g,a-19,b-h,38,h*2,bright?PINE:WELL);
                if(id==8&&bright)rect(g,a-16,b+14,32,2,SUN);
                if(id==1){
                    rect(g,a-16,b-7,32,14,((seed+s)&1)==i?SUN:SOFT);
                }else icon(g,piece(i),a,b,id==2?38:bright?29:25);
            }
        }
        bar(g,x+14,y+165,262,step,total,MINT);
        txt(g,"Готово  "+step+" / "+total,14,174,MINT,85);
        txt(g,"Esc • продолжить позже",133,174,SOFT,144);
        if(drag>=0){
            if(id==1)rect(g,cx(drag)-16,cy(drag)-7+Math.clamp(my-dy,0,54),32,14,SUN);
            else icon(g,piece(drag),mx-x,my-y,29);
        }else if(id==2&&hover>=0)icon(g,Items.SHEARS,mx-x+9,my-y,19);
        super.render(g,mx,my,t);
    }
}
