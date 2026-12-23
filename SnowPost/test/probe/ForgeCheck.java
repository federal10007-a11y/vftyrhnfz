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

            DuoTest.registerPlayer = p -> ((TestRoster)DuoTest.server.getPlayerList()).farmcheckPlayers().add(p);
            DuoTest.main(new String[]{"verify"});
        } catch(Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }
}

