package net.rafa.rustcraft.thirst;

import net.minecraft.server.network.ServerPlayerEntity;
import net.rafa.rustcraft.config.ModGameRules;
import net.rafa.rustcraft.config.RustConfig;
import net.rafa.rustcraft.data.PlayerStats;

/** The one place where drinking water changes a player's stats (world sips and containers both come here). */
public final class Hydration {
    private Hydration() {}

    /** Whether thirst is active for this player: the game rule is on and the player is not in creative/spectator. */
    public static boolean applies(ServerPlayerEntity player) {
        return player.getServer() != null
                && player.getServer().getGameRules().getBoolean(ModGameRules.THIRST_ENABLED)
                && !player.isCreative() && !player.isSpectator();
    }

    /** One sip of this water. */
    public static void sip(ServerPlayerEntity player, WaterType type) {
        if (!applies(player)) {
            return;
        }
        RustConfig config = RustConfig.get();
        PlayerStats.set(player, ThirstMath.sip(PlayerStats.get(player), type, config.drinking, config.thirst.exhaustionLimit));
    }
}
