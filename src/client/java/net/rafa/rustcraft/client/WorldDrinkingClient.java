package net.rafa.rustcraft.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.rafa.rustcraft.networking.DrinkWaterC2SPayload;

/**
 * Detects "sneak + hold right-click on water with empty hands" and asks the server for a sip. Vanilla sends no
 * use packet for an empty hand looking at open water, so there is nothing to hook on the server. The server checks
 * everything again and has its own cooldown ({@code drinking.worldSipCooldownTicks}); the delay here only keeps
 * the client from sending a packet every tick.
 */
public final class WorldDrinkingClient {
    private static final int SEND_DELAY_TICKS = 10;
    private static int delay;

    private WorldDrinkingClient() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(WorldDrinkingClient::tick);
    }

    private static void tick(MinecraftClient client) {
        if (delay > 0) {
            delay--;
        }
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.currentScreen != null || delay > 0
                || !ClientServerConfig.thirstEnabled() || player.isCreative() || player.isSpectator()
                || !player.isSneaking() || !client.options.useKey.isPressed()
                || !player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty()) {
            return;
        }
        HitResult hit = player.raycast(player.getBlockInteractionRange(), 1.0f, true);
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        FluidState fluid = client.world.getFluidState(blockHit.getBlockPos());
        if (fluid.isIn(FluidTags.WATER) && fluid.isStill()) {
            ClientPlayNetworking.send(DrinkWaterC2SPayload.INSTANCE);
            delay = SEND_DELAY_TICKS;
        }
    }
}
