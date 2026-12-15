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
            DuoTest.verifyMod=MaskTest::run;
            DuoTest.verifyHealth=MaskTest::hearts;
            DuoTest.main(new String[]{"verify"});
        } catch(Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}
