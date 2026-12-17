package farm;

import static farm.FarmRound.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import net.minecraft.network.chat.Component;


public final class Powers {
    static void run(Entity e,String cmd){
        e.getServer().getCommands().performPrefixedCommand(e.createCommandSourceStack().withPermission(2).withSuppressedOutput(),cmd);
    }
    static void hint(ServerPlayer p,String s){p.displayClientMessage(Component.literal(s),true);}
    static void sound(ServerPlayer p,String s){run(p,"playsound "+s+" master @a ~ ~ ~ 0.65 1.1");}
    static boolean tag(Entity e,String key){return e.getTags().contains(key);}
    static void timer(Entity e,String key,int n){
        var b=e.getServer().getScoreboard();b.getOrCreatePlayerScore(e,b.getObjective(key)).set(n);
    }
    static Entity target(ServerPlayer p,boolean day){
        Vec3 a=p.getEyePosition(),z=p.pick(24,1,false).getLocation();
        Entity pick=null;
        double best=a.distanceToSqr(z)+.0001;
        for(var e:p.level().getEntities(p,new AABB(a,z).inflate(2),e->!e.isSpectator() && e.isAlive() &&
            !tag(e,"veiled") && (tag(e,"illusion")&&!tag(e,"landing")&&!tag(e,"flying_hay") || tag(e,day?"suspect":"beast")))){
            var box=e.getBoundingBox().inflate(.09);
            var impact=box.contains(a)?a:box.clip(a,z).orElse(null);
            if(impact!=null && a.distanceToSqr(impact)<best){pick=e;best=a.distanceToSqr(impact);}
        }
        return pick;
    }
    static void note(ServerPlayer p,int id){
        set(p,"note",id);set(p,"noted",18);
    }
    static boolean clear(ServerPlayer p,Vec3 from,ServerPlayer other){
        Vec3 a=from.add(0,1.05,0),b=other.position().add(0,1.05,0);
        return p.level().clip(new net.minecraft.world.level.ClipContext(a,b,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
    static void strike(ServerPlayer p,ServerPlayer other){
        boolean vest=score(other,"vest")>0;
        if(tag(p,"veiled"))run(p,"function farm:unveil");
        run(other,"function farm:caught");
        note(p,vest?2:1);
        note(other,vest?3:4);
        p.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);
    }
    // Same per-farmer immunity for touch, click and sprint, including two monsters.
    public static void contact(ServerPlayer p,boolean click){
        if(!tag(p,"beast")||p.isSpectator()||!Mask.night(p)||tag(p,"repelled"))return;
        if(click && score(p,"claw")>0)click=false;
        if(click)set(p,"claw",10);
        ServerPlayer best=null;
        double distance=Double.MAX_VALUE;
        boolean guarded=false,blocked=false;
        var front=Vec3.directionFromRotation(0,p.getYRot());
        for(var other:p.serverLevel().players()){
            if(!tag(other,"farmer")||tag(other,"sheltered")||other.isSpectator())continue;
            var delta=other.position().subtract(p.position());
            double d=delta.horizontalDistanceSqr();
            if(Math.abs(delta.y)>1.25 || d>2.45*2.45)continue;
            if(d>1.82*1.82 && (!click||front.dot(delta)<.55*Math.sqrt(d)))continue;
            if(!clear(p,p.position(),other)){blocked=true;continue;}
            if(score(other,"safe")>0){guarded=true;continue;}
            if(d<distance){best=other;distance=d;}
        }
        if(best!=null)strike(p,best);
        else if(click || (guarded && score(p,"noted")==0))
            note(p,guarded?5:blocked?6:7);
    }
    static void farmer(ServerPlayer p,boolean day,int action){
        boolean held=FarmRules.gear(p.getMainHandItem());
        int left=score(p,"refill"),loaded=score(p,"loaded"),total=score(p,"flash");
        if(!held||tag(p,"sheltered")){
            if(left>0)set(p,"refill",0);
            return;
        }
        if(left>0){
            set(p,"refill",left-1);
            if(left==1){
                set(p,"loaded",Math.min(3,total));
                sound(p,"item.crossbow.loading_end");
            }
            return;
        }
        if(action==6){
            if(loaded>=3){hint(p,"Магазин полон");return;}
            if(total<=loaded){hint(p,"Нет запаса • купи патроны у Марты");return;}
            set(p,"refill",30);
            sound(p,"item.crossbow.loading_start");
            return;
        }
        if(action!=3 && action!=4)return;
        boolean paint=action==4;
        if(paint&&!day || score(p,"cooldown")>0)return;
        String pool=paint?"dye":"flash";
        if(score(p,pool)<=0){hint(p,paint?"Краска закончилась":"Нет патронов • загляни к Марте");return;}
        if(!paint&&loaded<=0){hint(p,"R • перезарядить");return;}
        var hit=target(p,day);
        if(paint && hit==null)return;
        if(!paint)set(p,"loaded",loaded-1);
        set(p,pool,score(p,pool)-1);set(p,"cooldown",paint?6:day?10:30);
        sound(p,paint?"entity.slime.squish":"entity.firework_rocket.blast");
        if(hit==null){note(p,7);return;}
        if(paint){note(p,8);timer(hit,"painted",1200);run(hit,"effect give @s glowing 60 0 true");return;}
        if(tag(hit,"illusion")){hit.discard();note(p,9);return;}
        if(day){
            if(tag(hit,"herd")){
                hit.removeTag("herd");hit.removeTag("suspect");hit.addTag("farm_vanish");
                note(p,10);
            }else if(hit instanceof ServerPlayer victim)Capture.reveal(p,victim);
        }else {run(hit,"function farm:hit");note(p,11);}
    }
    static void copy(ServerPlayer p,Entity e,int ticks){
        e.moveTo(p.getX(),p.getY(),p.getZ(),p.getYRot(),0);e.addTag("illusion");
        e.setInvulnerable(true);e.setSilent(true);
        p.serverLevel().addFreshEntity(e);timer(e,"lifetime",ticks);
    }
    static void veil(ServerPlayer p,boolean day){
        if(day){
            var mask=Mask.of(p);
            if(mask==null || score(p,"food")<2){hint(p,"Нужно 2 еды");return;}
            Animal a=mask.type.create(p.level());a.setNoAi(true);copy(p,a,40);
            set(p,"food",score(p,"food")-2);
        }
        p.addTag("veiled");set(p,"hidden",day?40:60);
        run(p,"attribute @s minecraft:generic.scale modifier add farm:veil 0 add_value");
        run(p,"effect give @s invisibility 3 0 true");
        run(p,"particle reverse_portal ~ ~1 ~ .35 .6 .35 .1 22");
        sound(p,"entity.enderman.teleport");set(p,"skillcd",600);
    }
    static boolean takeHay(ServerPlayer p){
        for(BlockPos b:BlockPos.betweenClosed(p.blockPosition().offset(-2,-1,-2),p.blockPosition().offset(2,2,2)))
            if(p.level().getBlockState(b).is(Blocks.HAY_BLOCK)){
                set(p,"hay",1);run(p,"attribute @s minecraft:generic.scale modifier add farm:hay 0 add_value");
                sound(p,"block.grass.break");return true;
            }
        hint(p,"Подойди к тюку сена");return false;
    }
    static Vec3 forward(ServerPlayer p,float distance,boolean dash){
        var step=Vec3.directionFromRotation(0,p.getYRot()).scale(.25);
        var pos=p.position();
        for(int i=0;i<distance*4;i++){
            var next=pos.add(step);
            if(!p.level().noCollision(p,p.getBoundingBox().move(next.subtract(p.position()))))break;
            pos=next;
            if(dash){
                for(var other:p.serverLevel().players())if(tag(other,"farmer")&&!tag(other,"sheltered")&&other.distanceToSqr(pos)<2.8 && score(other,"safe")==0 && clear(p,pos,other)){
                    strike(p,other);return pos;
                }
            }
        }
        return pos;
    }
    record Flight(Vec3 start,Vec3 end){}
    static final java.util.Map<Entity,Flight> flights=new java.util.WeakHashMap<>();
    static void fly(ServerPlayer player){
        for(var it=flights.entrySet().iterator();it.hasNext();){
            var pair=it.next(); Entity e=pair.getKey();
            if(e==null||e.isRemoved()){it.remove();continue;}
            if(e.level()!=player.level())continue;
            var board=player.getScoreboard();
            var life=board.getPlayerScoreInfo(e,board.getObjective("lifetime"));
            if(life==null){it.remove();continue;}
            double t=Math.clamp((21-life.value())/20d,0d,1d);
            Flight flight=pair.getValue();
            e.setPos(flight.start.lerp(flight.end,t).add(0,6*t*(1-t),0));
        }
    }
    static void monster(ServerPlayer p,boolean day,int action){
        int id=score(p,"breed"),hidden=score(p,"hidden");
        if(hidden>0){
            if(hidden==1)run(p,"function farm:unveil");else set(p,"hidden",hidden-1);
            return;
        }
        if(!day && id==4 && p.tickCount%12==0 && p.getDeltaMovement().horizontalDistanceSqr()>.003)sound(p,"entity.iron_golem.step");
        if(!day && id==4 && action==2 && score(p,"hay")==0){takeHay(p);return;}
        int feast=score(p,"feast");
        if(!day && id==2 && (feast>0||action==1&&score(p,"skillcd")==0)){
            int hp=score(p,"lives"),cap=score(p,"hpmax");
            if(hp>=cap){hint(p,"Здоровье полное");return;}
            var herd=p.level().getEntitiesOfClass(Animal.class,p.getBoundingBox().inflate(2.5),a->tag(a,"herd")&&p.distanceToSqr(a)<6.25);
            if(herd.isEmpty()){set(p,"feast",0);hint(p,"Оставайся рядом с животным");return;}
            if(feast==0){set(p,"feast",30);sound(p,"entity.generic.eat");return;}
            set(p,"feast",feast-1);
            if(feast==1){
                var a=herd.getFirst();a.removeTag("herd");a.removeTag("suspect");a.addTag("farm_vanish");
                set(p,"lives",Math.min(cap,hp+4));set(p,"skillcd",400);sound(p,"entity.player.burp");
            }
            return;
        }
        if(action!=1||score(p,"skillcd")>0||score(p,"bite")>0||tag(p,"repelled")||tag(p,"revealed")&&day)return;
        switch(id){
            case 1 -> {
                if(day){
                    run(p,"summon marker ~ ~ ~ {Tags:[\"crumb\",\"fresh\"]}");
                    run(p,"scoreboard players set @e[tag=fresh] trail 400");run(p,"tag @e[tag=fresh] remove fresh");
                }else{
                    var a=new net.minecraft.world.entity.decoration.ArmorStand(p.level(),p.getX(),p.getY(),p.getZ());
                    a.setCustomName(Component.literal("farm_runner"));a.setInvisible(true);a.setNoGravity(true);a.addTag("runner");
                    copy(p,a,160);sound(p,"entity.fox.screech");
                }
                set(p,"skillcd",day?900:700);
            }
            case 3 -> {
                if(day){
                    run(p,"effect give @s speed 3 2 true");
                    for(var a:p.level().getEntitiesOfClass(Animal.class,p.getBoundingBox().inflate(6),a->tag(a,"herd"))){
                        var d=a.position().subtract(p.position()).normalize().scale(5);
                        a.getNavigation().moveTo(a.getX()+d.x,a.getY(),a.getZ()+d.z,1.3);
                    }
                }else{
                    Vec3 to=forward(p,7,true);
                    p.connection.teleport(to.x,to.y,to.z,p.getYRot(),p.getXRot());
                    run(p,"particle cloud ~ ~0.3 ~ .25 .2 .25 .04 14");
                }
                sound(p,"entity.horse.gallop");set(p,"skillcd",day?800:240);
            }
            case 4 -> {
                if(day){run(p,"kill @e[tag=crumb,distance=..4]");sound(p,"block.rooted_dirt.break");}
                else{
                    if(score(p,"hay")==0){hint(p,"F • возьми сено у тюка");return;}
                    set(p,"hay",0);run(p,"attribute @s minecraft:generic.scale modifier remove farm:hay");
                    Vec3 to=forward(p,10,false);
                    var a=net.minecraft.world.entity.EntityType.MARKER.create(p.level());a.addTag("landing");
                    copy(p,a,21);a.setPos(to);
                    var bale=net.minecraft.world.entity.EntityType.BLOCK_DISPLAY.create(p.level());
                    var state=new net.minecraft.nbt.CompoundTag();
                    state.put("block_state",net.minecraft.nbt.NbtUtils.writeBlockState(Blocks.HAY_BLOCK.defaultBlockState()));
                    state.putInt("teleport_duration",1);
                    bale.load(state);bale.addTag("flying_hay");
                    copy(p,bale,21);
                    bale.setPos(p.getX()-.5,p.getY()+2,p.getZ()-.5);
                    flights.put(bale,new Flight(bale.position(),to.add(-.5,0,-.5)));
                    sound(p,"entity.ravager.attack");
                }
                set(p,"skillcd",day?900:500);
            }
            case 5 -> veil(p,day);
        }
    }
    public static void update(ServerPlayer p,int phase,int role){
        if(!flights.isEmpty())fly(p);
        int action=score(p,"power");
        if(action!=0)set(p,"power",0);
        if(p.isSpectator()||phase<1||phase>2)return;
        if(tag(p,"revealed")||score(p,"dazed")>0)return;
        if(Capture.act(p,phase,role,action))return;
        if(role==1)farmer(p,phase==1,action);
        if(role==2){
            if(phase==2 && tag(p,"repelled")){
                if(score(p,"feast")>0)set(p,"feast",0);
                return;
            }
            if(phase==2 && score(p,"outside")>0 && score(p,"breed")==5)action=0;
            monster(p,phase==1,action);
            if(phase==2 && !tag(p,"repelled"))contact(p,action==5);
        }
    }
}
