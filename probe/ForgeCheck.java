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
