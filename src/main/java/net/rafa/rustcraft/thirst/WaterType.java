package net.rafa.rustcraft.thirst;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/**
 * The kinds of drinking water, like in Rust: sea water is salty, rivers, lakes and rain are fresh, and purified
 * water is the safe one. What each one does is in {@link ThirstMath#sip} and the {@code drinking} config section.
 */
public enum WaterType {
    FRESH("fresh"),
    SALT("salt"),
    PURIFIED("purified");

    private final String id;

    WaterType(String id) {
        this.id = id;
    }

    /** Lang key of the tooltip line that names this water. */
    public String tooltipKey() {
        return "tooltip.rustcraft.water." + id;
    }

    /** Ocean and beach biomes have salt water; everything else (rivers, lakes, swamps...) is fresh. */
    public static WaterType ofBiome(boolean oceanOrBeach) {
        return oceanOrBeach ? SALT : FRESH;
    }

    /** The water at a position, decided by its biome. */
    public static WaterType at(World world, BlockPos pos) {
        RegistryEntry<Biome> biome = world.getBiome(pos);
        return ofBiome(biome.isIn(BiomeTags.IS_OCEAN) || biome.isIn(BiomeTags.IS_BEACH));
    }
}
