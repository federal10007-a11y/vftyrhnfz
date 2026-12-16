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
    static void handView() throws Exception {
        // Check the packaged mesh at both extremes of the idle animation.
        try (var jar=new java.util.zip.ZipFile("mods/farm-masks-forge-1.21.1-"+ModList.get().getModContainerById("farm_masks").orElseThrow().getModInfo().getVersion()+".jar");
             var input=jar.getInputStream(jar.getEntry("assets/farm_masks/khutor.json"))){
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
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.start();
            DuoTest.registerPlayer = player -> ((TestRoster)DuoTest.server.getPlayerList())
                .farmcheckPlayers().add(player);
            Class.forName("net.minecraft.client.gui.Gui",false,ForgeCheck.class.getClassLoader());
            Class.forName("farm.FieldBook$Store",false,ForgeCheck.class.getClassLoader());
            for(String cl:new String[]{"farm.Bestiary","farm.Stage","net.minecraft.client.renderer.entity.EntityRenderDispatcher","net.minecraft.client.renderer.ItemInHandRenderer"}) Class.forName(cl,false,ForgeCheck.class.getClassLoader());
            DuoTest.contactTick=()->DuoTest.server.getPlayerList().getPlayers().forEach(p->farm.Powers.contact(p,false));
            handView();
            DuoTest.syncAction=farm.FarmRound::tick;
            DuoTest.verifyBreeds=BreedTest::test;
            DuoTest.verifyEconomy=EconomyTest::run;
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
