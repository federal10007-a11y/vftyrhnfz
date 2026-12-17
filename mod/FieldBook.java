package farm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static farm.FarmRound.*;

@Mod.EventBusSubscriber(value=Dist.CLIENT,modid="farm_masks")
public final class FieldBook {
    static final int PAPER=0xfffdf3d7, SUN=0xffffc761, MINT=0xff99edb4, ICE=0xff98defb, ROSE=0xffff9582, INK=0xec162931, SOFT=0xffb5c8ca;
    static int v(String key){
        var level=Minecraft.getInstance().level;
        if(level==null)return 0;
        var board=level.getScoreboard();
        var obj=board.getObjective(UI);
        if(obj==null)return 0;
        var s=board.getPlayerScoreInfo(ScoreHolder.forNameOnly(key),obj);
        return s==null?0:s.value();
    }
    static void tile(GuiGraphics g,int x,int y,int w,int h,int accent){
        g.fill(x+2,y+2,x+w+1,y+h+2,0x64030608);
        g.fill(x,y+2,x+w,y+h-2,INK);
        g.fill(x+2,y,x+w-2,y+2,INK);
        g.fill(x+2,y+h-2,x+w-2,y+h,INK);
        g.fill(x,y+3,x+2,y+h-3,accent);
    }
    static void label(GuiGraphics g,String text,int x,int y,int color,int max){
        var f=Minecraft.getInstance().font;
        float scale=Math.min(1f,(float)max/Math.max(1,f.width(text)));
        g.pose().pushPose();g.pose().translate(x,y,0);
        g.pose().scale(scale,scale,1);
        g.drawString(f,text,0,0,color,false);g.pose().popPose();
    }
    static void bar(GuiGraphics g,int x,int y,int width,int at,int max,int color){
        g.fill(x,y,x+width,y+3,0xff3f5256);
        g.fill(x,y,x+(int)(width*Math.clamp(at,0,max)/(double)Math.max(1,max)),y+3,color);
    }
    static String headTo(int x,int z){
        var p=Minecraft.getInstance().player;
        double dx=x+.5-p.getX(),dz=z+.5-p.getZ(),d=Math.hypot(dx,dz);
        if(d<=2.3)return FarmKeys.use();
        int dir=Math.floorMod((int)Math.round((Math.toDegrees(Math.atan2(-dx,dz))-p.getYRot())/45),8);
        return new String[]{"↑","↗","→","↘","↓","↙","←","↖"}[dir]+" "+Math.round(d)+" м";
    }
    static final float[] SCALES={.86f,1f,1.18f};
    static int scaleIndex=0;
    static void toggleSize(){
        scaleIndex=(scaleIndex+1)%SCALES.length;
        Minecraft.getInstance().player.displayClientMessage(Component.literal("Интерфейс • "+Math.round(SCALES[scaleIndex]*100)+"%"),true);
    }
    static final String[] NOTES={"","Попадание • −7 ♥","Удар принял жилет","Жилет спас тебя","Получено • −7 ♥","Фермер под защитой","Мешает преграда","Мимо","Метка поставлена","Это двойник","Обычное животное","Попадание • −8 ♥"};
    static void feedback(GuiGraphics g,int w,int h,boolean farmer,boolean day){
        int n=Math.clamp(v("note"),0,NOTES.length-1);
        boolean stunned=!farmer&&!day&&v("stun")>0;
        if(stunned||v("noted")>0&&n>0){
            String msg=stunned?"Оглушение • "+((v("stun")+1)/2)/10f+" с":NOTES[n];
            int tint=stunned||n==4?ROSE:n==1||n==8||n==11?MINT:SUN;
            int width=Math.min(146,Minecraft.getInstance().font.width(msg)+17);
            int x=(w-width)/2,y=h/2+17;
            tile(g,x,y,width,18,tint);label(g,msg,x+8,y+5,tint,width-14);
        }
        int delay=farmer?v("cooldown"):v("claw");
        if(delay>0)bar(g,w/2-13,h/2+9,26,delay,farmer?(day?10:30):10,ICE);
    }
    public static void render(GuiGraphics g){
        var mc=Minecraft.getInstance();
        if(mc.options.hideGui||mc.player==null||mc.screen!=null||mc.getDebugOverlay().showDebugScreen())return;
        if(!farmMap())return;
        float scale=Math.min(SCALES[scaleIndex],Math.min(g.guiWidth()/320f,g.guiHeight()/230f));
        g.pose().pushPose();g.pose().scale(scale,scale,1);
        try{drawHud(g,(int)(g.guiWidth()/scale),(int)(g.guiHeight()/scale));}
        finally{g.pose().popPose();}
    }
    // The diagram shows the whole circle even when the actual edge is far away.
    static void drawRing(GuiGraphics g,int x,int y,int radius,double dx,double dz,boolean outside){
        tile(g,x-27,y-27,56,56,outside?ROSE:SUN);
        double world=Math.max(radius,Math.hypot(dx,dz))/.84;
        double scale=24/world;
        int r=(int)Math.round(radius*scale);
        for(int n=0;n<72;n++){
            double a=n*(Math.PI/36);
            int px=x+(int)Math.round(Math.cos(a)*r),pz=y+(int)Math.round(Math.sin(a)*r);
            g.fill(px,pz,px+2,pz+2,SUN);
        }
        g.fill(x-1,y-1,x+2,y+2,SOFT);
        int px=x+(int)Math.round(dx*scale),pz=y+(int)Math.round(dz*scale);
        g.fill(px-2,pz-2,px+3,pz+3,outside?ROSE:ICE);
    }
    static void drawHud(GuiGraphics g,int w,int h){
        var mc=Minecraft.getInstance();
        int phase=v("phase"),role=v("role");
        if(phase==0 && farmMap()){int x=w/2-92;tile(g,x,7,184,19,SUN);label(g,FarmKeys.label(FarmKeys.SIZE)+" • Размер   "+FarmKeys.label(FarmKeys.CLASS)+" • "+Bestiary.N[Math.clamp(v("wish"),0,6)],x+9,13,PAPER,167);return;}
        if(v("held")==1){
            tile(g,w/2-101,8,202,32,SUN);
            label(g,"В ПЛЕНУ   •   Камера напарника",w/2-94,14,SUN,188);
            label(g,phase==1?"Развязано узлов  "+v("knots")+" / 3":"Напарник может разрезать верёвку",w/2-94,27,PAPER,188);
            return;
        }
        if(phase<1||phase>2||role==0||mc.player.isSpectator())return;
        int sec=Math.max(0,v("time"));
        boolean day=phase==1, farmer=role==1;
        feedback(g,w,h,farmer,day);
        int ev=v("event"),state=v("state"),radius=v("zone"),out=v("outside");
        if(radius>0){
            String where=Math.hypot(mc.player.getX()-.5,mc.player.getZ()-.5)<2.4?"В центре":headTo(0,0);
            double dx=mc.player.getX()-.5,dz=mc.player.getZ()-.5;
            boolean beyond=Math.hypot(dx,dz)>radius;
            String msg=(beyond?"За кольцом • −3 ♥/с":"Кольцо • "+radius+" м")+"   "+where;
            tile(g,w/2-106,h-70,212,18,beyond?ROSE:SUN);
            bar(g,w/2-103,h-55,206,beyond?20-out%20:radius-18,beyond?20:114,beyond?ROSE:SUN);
            label(g,msg,w/2-98,h-65,PAPER,196);
            if(w>=420)drawRing(g,w-39,h-92,radius,dx,dz,beyond);
        }else if(ev>=1 && ev<=3 && state<3){
            String hint=switch(ev){case 1->"Ветер крепчает…";case 2->"Вдалеке звенят монеты…";default->"Мельница набирает ход…";};
            String name=switch(ev){case 1->"Попутный ветер";case 2->"Ярмарка";default->"Быстрый ритм";};
            String bonus=switch(ev){case 1->"Скорость +15%";case 2->farmer?"+2 монеты":day?"+1 сытость":"Талант обновлён";default->farmer?"Пауза вдвое короче":"Талант быстрее ×2";};
            String msg=state==0?hint+"   "+v("eta")+" с":state==1?name+" через "+v("eta")+" с":name+" • "+bonus;
            int y=h-68;
            tile(g,w/2-94,y,188,17,state==0?ICE:SUN);
            label(g,msg,w/2-86,y+5,PAPER,172);
        }
        int a=day?SUN:ICE;
        int x=w/2-39;
        tile(g,x,7,78,19,a);
        label(g,(day?"ДЕНЬ":"НОЧЬ")+"  "+sec/60+":"+(sec%60<10?"0":"")+sec%60,x+9,13,sec<=20?ROSE:a,63);
        int width=Math.min(156,w/2-13), left=7,top=w<420?31:7;
        int rescue=v("rescue");
        if(v("dazed")>0 || v("escape")>0 || rescue>0 || !day&&farmer&&v("medkit")==1 || day&&v("rope")==1){
            int bx=w-113, by=top+71;
            String action;
            String info="";
            if(v("dazed")>0)action="Оглушение • "+((v("dazed")+19)/20)+" с";
            else if(v("escape")>0)action="Защита • "+((v("escape")+19)/20)+" с";
            else if(!day&&farmer&&v("medkit")==1){
                action=v("healing")>0?"Не двигайся":FarmKeys.label(FarmKeys.HEAL)+" • аптечка";
                info=v("healing")>0?((v("healing")+1)/2)/10f+" с":"2 секунды • +5";
            }else if(rescue==1){
                action="Захват • "+((v("tieTime")+19)/20)+" с";
                info=v("rope")==0?"Нужна верёвка":FarmKeys.label(FarmKeys.CAPTURE)+" • связать";
            }else if(rescue==2){
                action=farmer?"Монстр связан":day?FarmKeys.label(FarmKeys.CAPTURE)+" • развязать":FarmKeys.label(FarmKeys.CAPTURE)+" • освободить";
                info="Узлы "+v("knots")+"/3";
                if(!farmer){
                    String dir=headTo(v("tieX"),v("tieZ"));
                    info=(day?v("knots")+"/3  ":"")+(dir.equals(FarmKeys.use())?"Рядом":dir);
                }
            }else action="Верёвка • "+FarmKeys.label(FarmKeys.CAPTURE);
            if(rescue==1&&farmer&&v("rope")==1){
                String dir=headTo(v("tieX"),v("tieZ"));if(!dir.equals(FarmKeys.use()))info+=" "+dir;
            }
            tile(g,bx,by,106,info.isEmpty()?17:32,SUN);
            label(g,action,bx+6,by+5,SUN,94);
            if(!info.isEmpty())label(g,info,bx+6,by+17,PAPER,94);
            if(v("untie")>0)bar(g,bx+5,by+27,96,v("untie"),20,MINT);
        }
        tile(g,left,top,width,day?29:36,farmer?MINT:ROSE);
        label(g,farmer?"ФЕРМЕР":Bestiary.N[Math.clamp(v("breed"),0,5)],left+8,top+5,farmer?MINT:ROSE,60);
        if(!farmer){int ty=top+(day?94:40);tile(g,left,ty,width,19,ICE);label(g,Bestiary.talent(day),left+8,ty+5,PAPER,width-15);}
        boolean equipped=FarmRules.gear(mc.player.getMainHandItem());
        if(farmer && equipped && v("hiding")==0){
            int ammo=v("loaded"),reserve=Math.max(0,v("flash")-ammo),leftTime=v("refill");
            int ax=w-113,ay=top+(day&&v("mode")==2&&v("solo")==1?53:34);
            tile(g,ax,ay,106,32,ammo>0?SUN:ROSE);
            label(g,"Маг. "+ammo+"/3   Запас "+reserve,ax+7,ay+6,PAPER,93);
            String reload=leftTime>0?"Заряжаю • "+((leftTime+1)/2)/10f+" с":
                ammo==3?"Магазин полон":reserve>0?FarmKeys.label(FarmKeys.EAT)+" • перезарядить":"Запас у Марты";
            label(g,reload,ax+7,ay+18,ammo==0?ROSE:SUN,93);
            if(leftTime>0)bar(g,ax+7,ay+27,92,30-leftTime,30,MINT);
        }
        if(day && farmer){
            label(g,v("coins")+" мон.",left+width-49,top+5,SUN,45);
            label(g,!equipped?"Свободные руки • "+FarmKeys.use()+" у места": FarmKeys.use()+" • выстрел   "+FarmKeys.attack()+" • краска ×"+v("dye"),left+8,top+17,PAPER,width-14);
            int y=top+32;
            for(int i=0;i<3;i++){
                var j=JOBS[job(v("order"),i)];
                boolean done=(v("done")&(1<<i))!=0, carry=(v("parcel")&(1<<i))!=0, active=!done&&!carry&&WorkTable.near(job(v("order"),i));
                String dir=headTo(carry?0:j.x(),carry?0:j.z());
                int c=done?MINT:active?ICE:SUN;
                tile(g,left,y,width,25,c);
                label(g,(carry?"В лавку • ":"")+j.name(),left+8,y+4,done?SOFT:PAPER,width-56);
                label(g,done?"Готово":dir,left+width-44,y+4,c,40);
                int k=job(v("order"),i);
                int progress=Chores.progress(k,Chores.seed(v("order"),k,v("round")+v("batch")),v("job"+i));
                String next=active?(equipped?"Выбери пустой слот":FarmKeys.use()+" • начать"):carry?FarmKeys.use()+" по Марте":progress+" / "+Chores.total(k);
                label(g,done?"Оплачено":"+"+j.reward()+" мон.   "+next,left+8,y+14,done?MINT:active?ICE:SOFT,width-14);
                y+=28;
            }
            int right=w-113;
            tile(g,right,top,106,30,SUN);
            String shop=headTo(0,0);
            label(g,"ЛАВКА   "+(shop),right+8,top+5,SUN,94);
            label(g,"Патроны и защита",right+8,top+17,PAPER,94);
            if(v("mode")==2 && v("solo")==1)label(g,FarmKeys.TURN.getTranslatedKeyMessage().getString()+" • начать ночь",right+8,top+37,SUN,90);
        }else if(day){
            int food=v("food"),cap=v("cap");
            label(g,"Еда "+food+"/"+cap,left+width-65,top+5,SUN,60);
            bar(g,left+8,top+18,width-16,food,cap,SUN);
            tile(g,left,top+32,width,41,ROSE);
            label(g,v("bite")>0?"Оставайся рядом":v("wait")>0?FarmKeys.label(FarmKeys.EAT)+" • еда через "+v("wait")+" с":FarmKeys.attack()+" / "+FarmKeys.label(FarmKeys.EAT)+" • поглотить",left+8,top+37,PAPER,width-16);
            label(g,v("breed")==1?FarmKeys.MORPH.getTranslatedKeyMessage().getString()+"   Смена • "+(v("growcd")==0?"готово":(v("growcd")+19)/20+" с"):FarmKeys.MORPH.getTranslatedKeyMessage().getString()+"   Смена • 4 еды",left+8,top+49,food>=4||v("breed")==1?PAPER:SOFT,width-16);
            label(g,(v("ready")==1||v("mode")==3&&v("solo")==1)?FarmKeys.TURN.getTranslatedKeyMessage().getString()+"   Начать ночь":food>=cap?"Жди напарника":FarmKeys.TURN.getTranslatedKeyMessage().getString()+"   Нужна сытость",left+8,top+61,(v("ready")==1||v("mode")==3&&v("solo")==1)?SUN:SOFT,width-16);
            if(v("exposed")>0)label(g,"Оглушён • "+((v("exposed")+19)/20)+" с",left+8,top+79,ROSE,width-16);
        }else{
            int hp=v("lives"),cap=v("hpmax");
            label(g,"♥ "+hp+"/"+cap,left+width-62,top+5,ROSE,58);
            bar(g,left+8,top+16,width-16,hp,cap,ROSE);
            String tip=farmer&&!equipped?"Выбери «Хутор»":farmer?(v("flash")<1?"Нет патронов • в лавку":v("cooldown")>0?"Пауза "+((v("cooldown")+1)/2)/10f+" с":v("loaded")==0?FarmKeys.label(FarmKeys.EAT)+" • перезарядить":FarmKeys.use()+" • выстрел"):v("mode")==3?"К чучелу • "+headTo(0,16):FarmKeys.attack()+" • удар  /  касание";
            int nearest=Hunt.nearest(mc.player.getX(),mc.player.getZ());
            int[] door=Hunt.DOORS[nearest];
            String dir=headTo(door[0],door[1]);
            String type=nearest%2==0?"Стог":"Шкаф";
            String status=v("hiding")>0?"Укрытие • "+((v("hiding")+19)/20)+" с   "+FarmKeys.label(FarmKeys.COVER)+" • выйти":
                v("hidecd")>0?(farmer?"Укрытие":"Поиск")+" через "+((v("hidecd")+19)/20)+" с":
                v("spot")>0?(farmer?FarmKeys.label(FarmKeys.COVER)+" • спрятаться":FarmKeys.label(FarmKeys.COVER)+" • проверить"):
                dir.equals(FarmKeys.use())?"Подойди к фонарю":type+" • "+dir+"   "+FarmKeys.label(FarmKeys.COVER)+" рядом";
            tile(g,left,top+62,width,17,MINT);
            label(g,status,left+8,top+67,MINT,width-16);
            if(w>=454 && v("spot")>0&&v("hidecd")==0&&v("hiding")==0){
                String call=farmer?FarmKeys.label(FarmKeys.COVER)+" • спрятаться":FarmKeys.label(FarmKeys.COVER)+" • обыскать";
                tile(g,w/2-53,h/2-32,106,17,MINT);
                label(g,call,w/2-45,h/2-27,MINT,90);
            }
            if(v("hiding")>0)tip="Тихо… Тебя могут найти";
            label(g,tip,left+8,top+24,PAPER,width-16);
            if(farmer){
                String shop=headTo(0,0);
                tile(g,w-113,top,106,30,ICE);
                label(g,"ЛАВКА   "+(shop),w-105,top+5,ICE,94);
                label(g,v("coins")+" мон. • открыто",w-105,top+17,PAPER,94);
            }
            if(farmer && (v("safe")>0||v("vest")>0||v("boots")>0)){
                tile(g,left,top+39,width,18,MINT);
                label(g,v("safe")>0?"Защита • "+((v("safe")+19)/20)+" с":(v("vest")>0?"Жилет  ":"")+(v("boots")>0?"Сапоги":""),left+8,top+44,MINT,width-16);
            }
        }
    }

    @SubscribeEvent public static void voiceState(net.minecraftforge.event.TickEvent.ClientTickEvent.Post event){
        VoiceTeams.inRound=farmMap()&&(v("phase")==1||v("phase")==2);
    }
    static boolean farmMap(){
        var level=Minecraft.getInstance().level;
        return level!=null && level.getScoreboard().getObjective(UI)!=null;
    }
    private static boolean shopping(){
        int phase=v("phase");
        return (phase==1 || phase==2) && v("role")==1 && v("hiding")==0;
    }
    @SubscribeEvent public static void inventory(ScreenEvent.Opening e){
        if(e.getNewScreen() instanceof AbstractContainerScreen<?> && farmMap() && !(e.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen && shopping()))e.setCanceled(true);
    }
    @SubscribeEvent public static void open(PlayerInteractEvent.EntityInteract e){trade(e,e.getTarget());}
    @SubscribeEvent public static void openAt(PlayerInteractEvent.EntityInteractSpecific e){trade(e,e.getTarget());}
    private static void trade(PlayerInteractEvent e,Entity target){
        if(!target.level().isClientSide || !farmMap() || !target.hasCustomName() || !target.getName().getString().equals("Марта"))return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        var mc=Minecraft.getInstance();
        if(shopping() && mc.screen==null)mc.setScreen(new Store());
    }

    static final class PriceButton extends Button {
        PriceButton(int x,int y,int w,String text,OnPress handler){
            super(x,y,w,22,Component.literal(text),handler,DEFAULT_NARRATION);
        }
        @Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){
            int x=getX(),y=getY(),w=getWidth();
            boolean hot=active && isHoveredOrFocused();
            int shade=!active?0xff304348:hot?0xffffe29b:0xffe7b958;
            g.fill(x+2,y,x+w-2,y+22,shade);
            g.fill(x,y+2,x+w,y+20,shade);
            if(hot)g.fill(x+3,y+20,x+w-3,y+22,0xfffff1cd);
            var f=Minecraft.getInstance().font;
            String name=getMessage().getString();
            int size=Math.min(f.width(name),w-6);
            label(g,name,x+(w-size)/2,y+7,active?0xff182b2e:SOFT,w-6);
        }
    }
    static final class Store extends Screen {
        final ItemStack[] icons={new ItemStack(Items.GLOWSTONE_DUST),new ItemStack(Items.LEATHER_CHESTPLATE),
            new ItemStack(Items.LEATHER_BOOTS),new ItemStack(Items.GOLD_INGOT),new ItemStack(Items.LEAD),new ItemStack(Items.PAPER)};
        final int[] slots={0,3,1,2,5,4};
        final Button[] buttons=new Button[6];
        Button refresh;
        Store(){super(Component.literal("Лавка Марты"));}
        public boolean isPauseScreen(){return false;}
        boolean allowed(int i){return i!=4 || v("online")==7 && v("phase")==1 && v("rescue")!=2;}
        boolean full(int i){
            return switch(i){
                case 0,3 -> v("flash")+(i==3?3:1)>(v("phase")==2?8:6);
                case 1 -> v("vest")>0;
                case 2 -> v("boots")>0;
                case 4 -> v("rope")>0;
                default -> v("medkit")>0;
            };
        }
        void prices(){
            for(int i=0;i<6;i++)buttons[i].active=allowed(i)&&!full(i)&&v("coins")>=COST[i];
            if(refresh!=null){refresh.visible=v("phase")==1;refresh.active=v("done")==7&&v("parcel")==0;}
        }
        protected void init(){
            for(int n=0;n<6;n++){
                final int item=slots[n];
                buttons[item]=addRenderableWidget(new Button(width/2-144+(n%2)*146,height/2-68+n/2*45,142,41,Component.literal(ITEMS[item]),b->{
                    if(minecraft.player!=null&&shopping())Bestiary.send("farm_buy",item+1);
                },supply->supply.get()){
                    @Override public void renderWidget(GuiGraphics g,int mx,int my,float t){
                        int x=getX(),y=getY();
                        boolean hot=active&&isHoveredOrFocused();
                        int tint=hot?SUN:active?MINT:SOFT;
                        g.fill(x,y,x+142,y+41,hot?0xff385248:0xff233b40);
                        g.fill(x,y,x+2,y+41,tint);
                        g.fill(x+6,y+5,x+28,y+27,0xff152e36);
                        g.renderItem(icons[item],x+9,y+8);
                        label(g,ITEMS[item],x+33,y+5,PAPER,105);
                        String detail=!allowed(item)?"Днём при двух монстрах":switch(item){
                            case 0,3->"В запас • "+FarmKeys.label(FarmKeys.EAT);
                            case 4->FarmKeys.label(FarmKeys.CAPTURE)+" • связать";
                            case 5->FarmKeys.label(FarmKeys.HEAL)+" • +5 ночью";
                            default->INFO[item];
                        };
                        label(g,detail,x+33,y+17,SOFT,105);
                        String price=!allowed(item)?"Недоступно":full(item)?(item==0||item==3?"Лимит патронов":item==5&&v("medkit")==2?"Использовано":"Куплено"):
                            active?"Купить • "+COST[item]+" мон.":"Не хватает "+(COST[item]-v("coins"))+" мон.";
                        label(g,price,x+8,y+29,tint,128);
                    }
                });
            }
            refresh=addRenderableWidget(new PriceButton(width/2-143,height/2+72,205,"Новые задания",b->Bestiary.send("farm_buy",7)));
            prices();
            Button close=addRenderableWidget(new PriceButton(width/2+69,height/2+72,74,"Закрыть",b->onClose()));
            setInitialFocus(buttons[0].active?buttons[0]:close);
        }
        public void tick(){
            if(!shopping()||minecraft.player==null||minecraft.player.isSpectator()||minecraft.player.distanceToSqr(.5,64,-1.5)>20.25)onClose();
            else prices();
        }
        public void renderBackground(GuiGraphics g,int mx,int my,float t){}
        public void render(GuiGraphics g,int mx,int my,float t){
            g.fill(0,0,width,height,0x8808121a);
            int x=width/2-152,y=height/2-102;
            boolean night=v("phase")==2;
            tile(g,x,y,304,204,night?ICE:SUN);
            label(g,"ЛАВКА МАРТЫ",x+12,y+13,PAPER,99);
            label(g,night?"НОЧЬ":"ДЕНЬ",x+124,y+13,night?ICE:SUN,45);
            g.renderItem(new ItemStack(Items.GOLD_NUGGET),x+204,y+8);
            label(g,v("coins")+" мон.",x+224,y+13,SUN,65);
            if(night)label(g,"Патроны "+v("flash")+"/8    Запас "+Math.max(0,v("flash")-v("loaded")),x+12,y+181,PAPER,195);
            prices();super.render(g,mx,my,t);
        }
    }
}
