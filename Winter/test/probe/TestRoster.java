package farmcheck.mixin;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Forge exposes getPlayers() as a read-only view. Only the test server adds simulated players.
@Mixin(PlayerList.class)
public interface TestRoster {
    @Accessor(value="players", remap=false)
    List<ServerPlayer> farmcheckPlayers();
}
