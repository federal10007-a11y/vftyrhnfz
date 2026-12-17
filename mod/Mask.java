package farm;

import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public enum Mask {
    SHEEP("sheep", EntityType.SHEEP),
    COW("cow", EntityType.COW),
    PIG("pig", EntityType.PIG),
    CHICKEN("chicken", EntityType.CHICKEN);

    private static final ResourceLocation NIGHT = ResourceLocation.fromNamespaceAndPath("farm","night");
    public static boolean night(Player p) {
        return p.getAttributes()!=null && p.getAttribute(Attributes.SCALE)!=null &&
            p.getAttribute(Attributes.SCALE).hasModifier(NIGHT);
    }
    private static final Mask[] ALL = values();
    public final EntityType<? extends Animal> type;
    private final ResourceLocation marker;

    Mask(String name, EntityType<? extends Animal> type) {
        this.type = type;
        this.marker = ResourceLocation.fromNamespaceAndPath("farm", name);
    }

    // Vanilla syncs scale modifiers to tracking clients, including late arrivals.
    public static Mask of(Player player) {
        if (player.getAttributes() == null) return null;
        var scale = player.getAttribute(Attributes.SCALE);
        if (scale == null) return null;
        for (Mask mask : ALL) {
            if (scale.hasModifier(mask.marker)) return mask;
        }
        return null;
    }

    // Vanilla MoveControl puts the walking speed in both speed and forward input.
    // Players supply unit forward input. Match the acceleration on level ground.
    public double walkSpeed() {
        double stroll = switch(this) {
            case SHEEP -> .23;
            case COW -> .20;
            case PIG, CHICKEN -> .25;
        };
        return stroll*stroll;
    }

    // Keep motion history independent of the renderer's weak model cache.
    private static final WeakHashMap<Player,Motion> motion = new WeakHashMap<>();
    private static final class Motion {
        int last=-1, still, delay;
        double x,y,z;
        float heading, body, pitch, prevHead, prevBody, prevPitch, graze, previousGraze;
        Mask form;
        void update(Player p, Mask mask) {
            int now=p.tickCount;
            boolean first=form!=mask || now<last;
            if(!first && now==last) return;
            if(first){
                heading=body=p.yBodyRot;
                pitch=graze=0;
                still=0;
                delay=60+Math.floorMod(p.getUUID().hashCode(),21);
                form=mask;
            }
            prevHead=heading; prevBody=body; prevPitch=pitch; previousGraze=graze;
            double dx=p.getX()-x, dz=p.getZ()-z;
            boolean moving=first || dx*dx+dz*dz>.0001 || Math.abs(y-p.getY())>.02;
            still=moving?0:still+Math.min(now-last,80);
            last=now; x=p.getX(); y=p.getY(); z=p.getZ();
            int age=still-delay;
            if(age>=40) {
                still=0; delay=100+Math.floorMod(now+p.getId()*31,81);
                age=-1;
            }
            float target=age<0?0:Math.min(1f,Math.min(age,40-age)/6f);
            graze=Mth.approach(graze,target,.20f);
            float t=(now+p.getId()*37)*.07f;
            // Let the neck lead the body into turns and scan the herd while walking.
            float gaze=p.yHeadRot;
            float course=moving && dx*dx+dz*dz>.0001
                ? (float)Math.toDegrees(Math.atan2(-dx,dz)):body;
            float yaw=Mth.wrapDegrees(gaze-body);
            float rotation=moving?course:body+Math.copySign(Math.max(0,Math.abs(yaw)-35),yaw);
            body=Mth.approachDegrees(body,rotation,moving?8f:3f);
            float look=Mth.clamp(Mth.wrapDegrees(gaze-body),-42f,42f);
            float glance=look*.8f+Mth.sin(t*.87f)*(moving?8f:5f)+3f*Mth.sin(t*.41f);
            heading=Mth.approachDegrees(heading,body+glance*(1-graze),moving?12f:6f);
            heading=body+Mth.clamp(Mth.wrapDegrees(heading-body),-49f,49f);
            float base=Mth.clamp(p.getXRot()*.48f,-14f,22f)+1.4f*Mth.sin(t*1.6f)
                +(moving?2.8f*Mth.sin(t*4f):0f);
            float dip=switch(mask){
                case SHEEP -> 0;
                case COW -> 48+4*Mth.sin(t*5);
                case PIG -> 31+6*Mth.sin(t*6);
                case CHICKEN -> 30+24*Mth.sin(t*10);
            };
            pitch=Mth.approach(pitch,Mth.lerp(graze,base,dip),graze>0?(mask==CHICKEN?15:8):3.5f);
        }
    }

    private static final class GrazingSheep extends Sheep {
        private final Motion pose;
        GrazingSheep(Level level,Motion pose){ super(EntityType.SHEEP,level); this.pose=pose; }
        @Override public float getHeadEatPositionScale(float partial) {
            return Mth.lerp(partial,pose.previousGraze,pose.graze);
        }
        @Override public float getHeadEatAngleScale(float partial) {
            float down=getHeadEatPositionScale(partial);
            return Mth.lerp(down,getViewXRot(partial)*Mth.DEG_TO_RAD,
                .63f+.20f*Mth.sin((tickCount+partial)*.88f));
        }
    }

    public Animal modelFor(Player p,Animal animal) {
        Motion m=motion.computeIfAbsent(p,key->new Motion());
        m.update(p,this);
        if(animal==null || animal.getType()!=type) {
            animal=this==SHEEP?new GrazingSheep(p.level(),m):type.create(p.level());
            if(animal==null) return null;
        }
        animal.setPos(p.getX(),p.getY(),p.getZ());
        animal.xOld=animal.xo=p.xOld;
        animal.yOld=animal.yo=p.yOld;
        animal.zOld=animal.zo=p.zOld;
        animal.setYRot(m.body); animal.yRotO=m.prevBody;
        animal.setXRot(m.pitch); animal.xRotO=m.prevPitch;
        animal.yBodyRot=m.body; animal.yBodyRotO=m.prevBody;
        animal.yHeadRot=m.heading; animal.yHeadRotO=m.prevHead;
        if(animal.tickCount!=p.tickCount){
            if(animal instanceof net.minecraft.world.entity.animal.Chicken bird){
                bird.oFlap=bird.flap;
                bird.oFlapSpeed=bird.flapSpeed;
                bird.flapSpeed=Mth.approach(bird.flapSpeed,p.onGround()?0f:1f,.3f);
                bird.flap+=bird.flapSpeed*1.5f;
            }
            animal.tickCount=p.tickCount;
            animal.walkAnimation.update(p.walkAnimation.speed(),1f);
        }
        return animal;
    }
}
