package farm;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import java.io.*;

public final class Stage {
    record Bone(String name,float[] origin,float[][] cubes){}
    record Mesh(Bone[] bones,ResourceLocation texture){}
    static final Mesh[] models=new Mesh[7];
    static final String[] names={"","mimic","glutton","sprinter","heavy","mirage","khutor"};
    static Mesh model(int id){
        if(models[id]!=null)return models[id];
        String n=names[id];
        try(var r=Minecraft.getInstance().getResourceManager().openAsReader(ResourceLocation.fromNamespaceAndPath("farm_masks",n+".json"))){
            return models[id]=new Mesh(new Gson().fromJson(r,Bone[].class),ResourceLocation.fromNamespaceAndPath("farm_masks","textures/"+n+".png"));
        }catch(IOException e){throw new IllegalStateException(n,e);}
    }
    static boolean has(Player p,String name){
        var a=p.getAttribute(Attributes.SCALE);
        return a!=null && a.hasModifier(ResourceLocation.fromNamespaceAndPath("farm",name));
    }
    static final int[][] sides={{0,2,3,1,0,0,-1},{5,7,6,4,0,0,1},{4,6,2,0,-1,0,0},{1,3,7,5,1,0,0},{2,6,7,3,0,1,0},{4,0,1,5,0,-1,0}};
    static void cube(PoseStack st,VertexConsumer out,float[] c,int light){
        st.pushPose();st.translate(c[9],c[10],c[11]);
        if(c[8]!=0)st.mulPose(Axis.ZP.rotationDegrees(c[8]));
        if(c[7]!=0)st.mulPose(Axis.YP.rotationDegrees(c[7]));
        if(c[6]!=0)st.mulPose(Axis.XP.rotationDegrees(c[6]));
        st.translate(-c[9],-c[10],-c[11]);
        int tile=(int)c[12]/16+(int)c[13]/16*8;
        if(tile==13||tile==32||tile==33)light=LightTexture.FULL_BRIGHT;
        var pose=st.last();
        for(int[] f:sides)for(int j=0;j<4;j++){
            int v=f[j];
            out.addVertex(pose,c[(v&1)*3],c[1+((v>>1)&1)*3],c[2+(v>>2)*3])
              .setColor(-1).setUv(c[j<2?12:14]/128f,c[j==0||j==3?15:13]/80f)
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,f[4],f[5],f[6]);
        }
        st.popPose();
    }
    static void draw(int id,PoseStack st,MultiBufferSource buffers,int light,float t,float swing,float look,float pitch,boolean hay,float strike){
        Mesh m=model(id);
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(m.texture));
        float wave=Mth.sin(t*.12f);
        if(id==5)st.translate(0,1.3f*wave+1.5,0);
        for(Bone bone:m.bones){
            String part=bone.name;
            if(part.equals("hay")&&!hay)continue;
            st.pushPose();
            float[] o=bone.origin;
            st.translate(o[0],o[1],o[2]);
            int sign=part.endsWith("-1")?-1:1;
            if(part.startsWith("leg"))st.mulPose(Axis.XP.rotationDegrees(29*swing*sign));
            if(part.startsWith("arm")){
                float angle=(id==4&&hay&&sign==1)?-118:-sign*(swing*(id==3?34:18)+wave*4);
                if(sign<0)angle-=strike*(id==3?35:67);
                st.mulPose(Axis.XP.rotationDegrees(angle));
            }
            if(part.equals("head")){
                st.mulPose(Axis.YP.rotationDegrees(look));
                st.mulPose(Axis.XP.rotationDegrees(pitch+wave*3));
                if(id==1)st.mulPose(Axis.ZP.rotationDegrees(-10+wave*6));
            }
            if(part.equals("tail"))st.mulPose(Axis.YP.rotationDegrees(18*Mth.sin(t*.32f)));
            if(part.equals("jaw"))st.mulPose(Axis.XP.rotationDegrees(12*Mth.sin(t*.28f)));
            if(part.startsWith("wisp"))st.mulPose(Axis.XP.rotationDegrees(12*Mth.sin(t*.15f+o[0])));
            st.translate(-o[0],-o[1],-o[2]);
            for(float[] box:bone.cubes)cube(st,out,box,light);
            st.popPose();
        }
    }
    public static boolean render(Entity e,double x,double y,double z,float pt,PoseStack st,MultiBufferSource buffers,int light){
        int id=0;float t=e.tickCount+pt,yaw=e.getYRot(),look=0,pitch=0,swing=0;
        boolean hay=false,show=false;
        if(e instanceof Player p){
            if(p.isSpectator())return false;
            if(has(p,"veil")||has(p,"shelter"))return true;
            if(has(p,"farmer") && FarmRules.gear(p.getMainHandItem())){
                st.pushPose();st.translate(x,y+1.07,z);
                st.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt,p.yBodyRotO,p.yBodyRot)));
                st.translate(-.31,0,.37);
                st.mulPose(Axis.YP.rotationDegrees(38));st.mulPose(Axis.XP.rotationDegrees(14));
                st.scale(.042f,.042f,.042f);draw(6,st,buffers,light,t,0,0,0,false,0);st.popPose();
                return false;
            }
            if(!Mask.night(p))return false;
            id=1;for(int i=2;i<=5;i++)if(has(p,"form_"+i))id=i;
            hay=has(p,"hay");yaw=Mth.rotLerp(pt,p.yBodyRotO,p.yBodyRot);
            look=Mth.clamp(Mth.wrapDegrees(yaw-Mth.rotLerp(pt,p.yHeadRotO,p.yHeadRot)),-36,36);
            pitch=Mth.clamp(p.getViewXRot(pt)*.36f,-20,22);
            swing=Mth.sin(p.walkAnimation.position(pt)*.64f)*p.walkAnimation.speed(pt);
        }else if(e instanceof net.minecraft.world.entity.decoration.ArmorStand && e.hasCustomName()){
            String name=e.getName().getString();
            if(name.equals("farm_runner")){id=1;swing=Mth.sin(t*.5f);}
            else if(name.matches("farm_show_[1-5]")){id=name.charAt(10)-48;show=true;hay=true;}
            else return false;
        }else return false;
        st.pushPose();st.translate(x,y,z);st.mulPose(Axis.YP.rotationDegrees(-yaw));
        float scale=(show?.68f:1f)*switch(id){case 2->.078f;case 3->.083f;case 4->.057f;default->.065f;};
        st.scale(scale,scale,scale);
        float strike=e instanceof Player player?Mth.sin(player.getAttackAnim(pt)*Mth.PI):0;
        draw(id,st,buffers,light,t,swing,look,pitch,hay,strike);
        st.popPose();return true;
    }
    // Wrist pivots in Blockbench units. Use the same hand geometry and texture as F5.
    private static final float[][] WRIST={{},{9,5,3,.035f},{14,12,7,.022f},{5.5f,2,11,.036f},{18,15,8,.018f},{15,20,6,.035f}};
    private static float[] box(int tile,float x,float y,float z,float w,float h,float d){
        float u=tile%8*16,v=tile/8*16;
        return new float[]{x-w/2,y-h/2,z-d/2,x+w/2,y+h/2,z+d/2,0,0,0,x,y,z,u,v,u+16,v+16};
    }
    private static final float[][][] PAWS={
        {box(6,0,-1,3,5,5,9),box(7,0,1,2,5.4f,2,6),box(5,0,0,-2,4,4,3),box(2,0,0,-4,4,3.8f,2)},
        {box(2,0,0,2,5,5,10),box(7,0,.4f,2,5.2f,4.6f,3),box(6,.9f,.8f,-2,3.3f,3.5f,2),box(1,0,0,-4,5.2f,4.6f,2)},
        {box(16,0,0,3,5,5,10),box(17,0,.4f,-1,5.2f,4.6f,4),box(14,-1.3f,0,-4,2.4f,4,2),box(14,1.3f,0,-4,2.4f,4,2)},
        {box(6,0,0,2,5,3,9),box(7,0,1,1,5.5f,2,7),box(7,-2,0,-3,1.8f,1.8f,5),box(6,0,0,-3,1.8f,2,7),box(7,2,0,-3,1.8f,1.8f,4)}
    };
    public static void pawPose(PoseStack st,int side,int id,float hit,float eat,float bob){
        st.translate(side*(.415-.115*hit-.095*eat),-.323+bob*.65+.108*hit+.070*eat,-.70-.16*hit+.05*eat);
        st.scale(.68f,.68f,.68f);
        st.mulPose(Axis.YP.rotationDegrees(side*(19+16*hit)));
        st.mulPose(Axis.ZP.rotationDegrees(side*(-13+eat*21-hit*16)));
        if(id==0){
            st.mulPose(Axis.XP.rotationDegrees(26+eat*13));
            st.scale(side*.033f,.033f,.033f);
        }else{
            float[] a=WRIST[id];
            st.mulPose(Axis.XP.rotationDegrees(id==1?115:id==5?126:154));
            st.scale(side*a[3],a[3],a[3]);
            st.translate(-a[0],-a[1],-a[2]);
        }
    }
    public static float[][] handBoxes(int animal){return PAWS[animal];}
    public static void paws(Player p,float pt,PoseStack st,MultiBufferSource buffers,int light){
        if(p.isSpectator()||has(p,"veil"))return;
        Mask animal=Mask.of(p);
        int id=1;
        if(animal==null)for(int i=2;i<=5;i++)if(has(p,"form_"+i))id=i;
        var mesh=model(id);var out=buffers.getBuffer(RenderType.entityCutoutNoCull(mesh.texture));
        float t=p.tickCount+pt;
        float walk=Mth.sin(p.walkAnimation.position(pt)*.7f)*p.walkAnimation.speed(pt);
        int bite=FieldBook.v("bite"),feast=FieldBook.v("feast"),claw=FieldBook.v("claw");
        float eat=(bite>0||feast>0)?.62f+.38f*Mth.sin(t*1.35f):0;
        float reach=Math.max(Mth.sin(p.getAttackAnim(pt)*Mth.PI),claw>0?Mth.sin((10-claw+pt)*.31416f):0);
        for(int side=-1;side<=1;side+=2){
            float hit=side==1?reach:0;
            float bob=side*walk*.024f+.008f*Mth.sin(t*.14f+side);
            st.pushPose();
            pawPose(st,side,animal==null?id:0,hit,eat,bob);
            if(animal!=null){
                for(float[] c:PAWS[animal.ordinal()])cube(st,out,c,light);
            }else{
                for(Bone bone:mesh.bones)if(bone.name.equals("arm1"))
                    for(float[] c:bone.cubes)cube(st,out,c,light);
            }
            st.popPose();
        }
    }
    public static void handPose(PoseStack st,float time){
        st.translate(.29,-.245+.009*Mth.sin(time*.16f),-.62);
        st.mulPose(Axis.YP.rotationDegrees(195));
        st.mulPose(Axis.XP.rotationDegrees(-6));
        st.scale(.032f,.032f,.032f);
    }
    public static boolean hands(Player p,float pt,PoseStack st,MultiBufferSource buffers,int light){
        if(has(p,"shelter"))return true;
        if(p.isSpectator() || !FarmRules.gear(p.getMainHandItem()) || (!has(p,"farmer") && !(FieldBook.v("role")==1 &&
            (FieldBook.v("phase")==1 || FieldBook.v("phase")==2))))return false;
        st.pushPose();handPose(st,p.tickCount+pt);
        draw(6,st,buffers,light,0,0,0,0,false,0);
        st.popPose();return true;
    }
}
