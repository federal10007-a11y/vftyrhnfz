package farmcheck;

import farmcheck.mixin.TestRoster;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.ModWorkManager;
import net.minecraftforge.fml.common.Mod;

@Mod("farmcheck")
public final class ForgeCheck {
    static void pawView(java.util.zip.ZipFile jar) throws Exception {
        String[] model={"","mimic","glutton","sprinter","heavy","mirage"};
        for(int i=-3;i<model.length;i++){
            int id=Math.max(i,0);
            float[][] cubes=null;
            if(id==0)cubes=farm.Stage.handBoxes(-i);
            else try(var in=jar.getInputStream(jar.getEntry("assets/farm_masks/"+model[id]+".json"))){
                var bones=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonArray();
                for(var b:bones)if("arm1".equals(b.getAsJsonObject().get("name").getAsString()))
                    cubes=new com.google.gson.Gson().fromJson(b.getAsJsonObject().get("cubes"),float[][].class);
            }
            DuoTest.check(cubes!=null,"missing paw "+i);
            for(int side:new int[]{-1,1})for(int pose=0;pose<3;pose++){
                var stack=new com.mojang.blaze3d.vertex.PoseStack();
                farm.Stage.pawPose(stack,side,id,pose==1?1:0,pose==2?1:0,0);
                int seen=0;
                for(float[] c:cubes){
                    var v=new org.joml.Vector3f(c[9],c[10],c[11]);
                    stack.last().pose().transformPosition(v);
                    if(v.z<-.05 && Math.abs(v.y)<-.7f*v.z && Math.abs(v.x)<-1.23f*v.z)seen++;
                }
                DuoTest.check(seen>=2,"paw outside frame "+i+"/"+pose);
                float scale=stack.last().pose().getScale(new org.joml.Vector3f()).y;
                float baseline=new float[]{.033f,.035f,.022f,.036f,.018f,.035f}[id];
                DuoTest.check(Math.abs(scale/baseline-.68f)<.001f,"hand scale "+i+"/"+pose);
            }
        }
        System.out.println("PASS: four animal and five monster hands, both sides, idle, reach and eat");
    }
    static void handView() throws Exception {
        // Check the packaged mesh at both extremes of the idle animation.
        try (var jar=new java.util.zip.ZipFile("mods/farm-masks-forge-1.21.1-"+ModList.get().getModContainerById("farm_masks").orElseThrow().getModInfo().getVersion()+".jar");
             var input=jar.getInputStream(jar.getEntry("assets/farm_masks/khutor.json"))){
            try(var stream=jar.getInputStream(jar.getEntry("assets/farm_masks/models/item/khutor.json"))){
                var icon=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream)).getAsJsonObject();
                String path=icon.getAsJsonObject("textures").get("layer0").getAsString();
                DuoTest.check(path.equals("farm_masks:item/khutor")&&jar.getEntry("assets/farm_masks/textures/item/khutor.png").getSize()>0,"missing item atlas sprite");
            }
            pawView(jar);
            var model=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(input)).getAsJsonArray();
            for(float t:new float[]{9.82f,29.45f}){
                var stack=new com.mojang.blaze3d.vertex.PoseStack();
                farm.Stage.handPose(stack,t);
                int seen=0,total=0;
                for(var group:model)for(var cube:group.getAsJsonObject().getAsJsonArray("cubes")){
                    var box=cube.getAsJsonArray();
                    var v=new org.joml.Vector3f(box.get(9).getAsFloat(),box.get(10).getAsFloat(),box.get(11).getAsFloat());
                    stack.last().pose().transformPosition(v);
                    float extent=-v.z*.70f;
                    if(v.z<-.05 && Math.abs(v.y)<extent && Math.abs(v.x)<extent*1.77f)seen++;
                    total++;
                }
                DuoTest.check(total>0&&seen*2>=total,"first person geometry "+seen+"/"+total);
                System.out.println("PASS: hand projection "+seen+"/"+total);
            }
        }
    }
    public static void runChecks() {
        try {
            SharedConstants.tryDetectVersion();
            Bootstrap.bootStrap();
            ModLoader.get().gatherAndInitializeMods(ModWorkManager.syncExecutor(),
                ModWorkManager.parallelExecutor(), () -> {});
            var container = ModList.get().getModContainerById("farm_masks").orElseThrow();
            var info = container.getModInfo();
            if (!info.getDisplayName().equals("Farm Masks") || container.getMod()==null) {
                throw new AssertionError("Farm Masks failed to register");
            }
            System.out.println("Forge registered "+info.getDisplayName()+" "+info.getVersion());
            if(Boolean.getBoolean("farm.voiceProbe")){
                VoiceDiscovery.verify();
                java.nio.file.Files.createFile(java.nio.file.Path.of("voice-ok"));
                System.exit(0);
                return;
            }
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.start();
            DuoTest.registerPlayer = player -> ((TestRoster)DuoTest.server.getPlayerList())
                .farmcheckPlayers().add(player);
            Class.forName("net.minecraft.client.gui.Gui",false,ForgeCheck.class.getClassLoader());
            Class.forName("farm.FieldBook$Store",false,ForgeCheck.class.getClassLoader());
            for(String cl:new String[]{"farm.Bestiary","farm.WorkTable","farm.Stage","net.minecraft.client.renderer.entity.EntityRenderDispatcher","net.minecraft.client.renderer.ItemInHandRenderer"}) Class.forName(cl,false,ForgeCheck.class.getClassLoader());
            DuoTest.contactTick=()->DuoTest.server.getPlayerList().getPlayers().forEach(p->farm.Powers.contact(p,false));
            handView();
            var keyKind=com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM;
            int changed=org.lwjgl.glfw.GLFW.GLFW_KEY_F9;
            var abilities=Class.forName("farm.FarmKeys");
            for(String name:new String[]{"TURN","SIZE","EAT","MORPH","TALENT","HAY","COVER","CAPTURE","HEAL","CLASS"}){
                var field=abilities.getDeclaredField(name);field.setAccessible(true);
                var binding=(net.minecraft.client.KeyMapping)field.get(null);
                DuoTest.check(!binding.matches(changed,0),"unexpected original binding "+name);
                binding.setKey(keyKind.getOrCreate(changed));
                DuoTest.check(binding.matches(changed,0),"remapped binding "+name);
                binding.setKey(binding.getDefaultKey());
            }
            System.out.println("PASS: ten remappable farm keys");
            DuoTest.syncAction=farm.FarmRound::tick;
            DuoTest.verifyBreeds=BreedTest::test;
            DuoTest.verifyEconomy=EconomyTest::run;
            DuoTest.verifyCapture=CaptureTest::run;
            DuoTest.settle=MaskTest::settle;
            DuoTest.verifyMod=MaskTest::run;
            DuoTest.verifyHealth=MaskTest::hearts;
            DuoTest.main(new String[]{"verify"});
        } catch(Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}
