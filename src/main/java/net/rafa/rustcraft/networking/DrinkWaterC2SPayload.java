package net.rafa.rustcraft.networking;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.rafa.rustcraft.RustCraft;
import net.rafa.rustcraft.thirst.WorldDrinking;

/**
 * Client to server: "I am sneaking and looking at water with empty hands, let me take a sip".
 * Carries no data; the server checks everything itself, see {@link WorldDrinking}.
 */
public record DrinkWaterC2SPayload() implements CustomPayload {
    public static final DrinkWaterC2SPayload INSTANCE = new DrinkWaterC2SPayload();
    public static final CustomPayload.Id<DrinkWaterC2SPayload> ID =
            new CustomPayload.Id<>(Identifier.of(RustCraft.MOD_ID, "drink_water"));
    public static final PacketCodec<net.minecraft.network.PacketByteBuf, DrinkWaterC2SPayload> CODEC =
            PacketCodec.unit(INSTANCE);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static void registerPayload() {
        PayloadTypeRegistry.playC2S().register(ID, CODEC);
    }

    public static void registerReceiver() {
        ServerPlayNetworking.registerGlobalReceiver(ID, (payload, context) ->
                context.server().execute(() -> WorldDrinking.tryDrink(context.player())));
    }
}
