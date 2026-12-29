package net.rafa.rustcraft.thirst;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.event.GameEvent;
import net.rafa.rustcraft.config.RustConfig;
import net.rafa.rustcraft.data.PlayerStats;
import net.rafa.rustcraft.data.RustPlayerData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Drinking straight from the world (sneak + right-click on water with empty hands).
 * <p>
 * The client sends no use packet for an empty hand looking at open water, so the client detects it and sends
 * {@code DrinkWaterC2SPayload}. The server doesn't trust it: it re-checks the hands, the cooldown and does its own
 * raycast against water sources within reach.
 */
public final class WorldDrinking {
    private WorldDrinking() {}

    /** Game time of the last sip of each player. */
    private static final Map<UUID, Long> LAST_SIP = new HashMap<>();

    public static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST_SIP.remove(handler.player.getUuid()));
    }

    public static void tryDrink(ServerPlayerEntity player) {
        if (!player.isAlive() || !player.isSneaking() || !Hydration.applies(player)
                || !player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty()) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        Long last = LAST_SIP.get(player.getUuid());
        if (last != null && now - last < RustConfig.get().drinking.worldSipCooldownTicks) {
            return;
        }

        // A little more than the reach, because the client and the server see the player a tick apart
        double reach = player.getBlockInteractionRange() + 1.0;
        Vec3d from = player.getEyePos();
        Vec3d to = from.add(player.getRotationVec(1.0f).multiply(reach));
        BlockHitResult hit = world.raycast(new RaycastContext(from, to,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.SOURCE_ONLY, player));
        if (hit.getType() != HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).isIn(FluidTags.WATER)) {
            return;
        }

        WaterType type = WaterType.at(world, hit.getBlockPos());
        // Fresh water is not wasted on a full bar; salt water can always be drunk (and hurts)
        if (type != WaterType.SALT && PlayerStats.get(player).thirst() >= RustPlayerData.MAX_THIRST) {
            return;
        }

        LAST_SIP.put(player.getUuid(), now);
        Hydration.sip(player, type);
        // Sent from here (to this player too), so the arm only moves when a sip really happened
        player.swingHand(Hand.MAIN_HAND, true);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 0.5f, 1.0f);
        player.emitGameEvent(GameEvent.DRINK);
    }
}
