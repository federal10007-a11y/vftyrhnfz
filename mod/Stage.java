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
            if(has(p,"veil"))return true;
            if(has(p,"farmer")){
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
    public static void handPose(PoseStack st,float time){
        st.translate(.29,-.245+.009*Mth.sin(time*.16f),-.62);
        st.mulPose(Axis.YP.rotationDegrees(195));
        st.mulPose(Axis.XP.rotationDegrees(-6));
        st.scale(.032f,.032f,.032f);
    }
    public static boolean hands(Player p,float pt,PoseStack st,MultiBufferSource buffers,int light){
        if(p.isSpectator() || (!has(p,"farmer") && !(FieldBook.v("role")==1 &&
            (FieldBook.v("phase")==1 || FieldBook.v("phase")==2))))return false;
        st.pushPose();handPose(st,p.tickCount+pt);
        draw(6,st,buffers,light,0,0,0,0,false,0);
        st.popPose();return true;
    }
}
