package net.rafa.rustcraft.data;

import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.rafa.rustcraft.RustCraft;

/** The mod's data component types. P1.7 (protection) and P1.4 (hydration of foods) add theirs here. */
public final class ModComponents {
    private ModComponents() {}

    /** Sips left in a water container. No component means a full container. */
    public static final ComponentType<Integer> WATER_AMOUNT = Registry.register(Registries.DATA_COMPONENT_TYPE,
            Identifier.of(RustCraft.MOD_ID, "water_amount"),
            ComponentType.<Integer>builder().codec(Codecs.NONNEGATIVE_INT).packetCodec(PacketCodecs.VAR_INT).build());

    public static void register() {
        RustCraft.LOGGER.info("Registering Mod Components for " + RustCraft.MOD_ID);
    }
}
