package net.rafa.rustcraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.rafa.rustcraft.config.RustConfig;

/**
 * Everything the mod stores per player. Saved with the player through a Fabric data attachment.
 * New stats (radiation, bleeding, ...) are added here as new fields with a default, so old saves still load.
 *
 * @param thirstExhaustion hidden counter; thirst drops by 1 each time it reaches the config limit.
 *                         A float so drain multipliers (hot biomes, the Nether) aren't rounded away.
 * @param hydration        hidden hydration saturation, like vanilla food saturation: while it is above 0, each time
 *                         the exhaustion counter reaches the limit it goes down by 1 instead of thirst. Filled by
 *                         drinks, never above thirst, never sent to the client.
 */
public record RustPlayerData(int thirst, float thirstExhaustion, float hydration) {

    public static final int MAX_THIRST = 20;

    // Codec.FLOAT also reads the whole numbers that saves from before P1.1 contain
    public static final Codec<RustPlayerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("thirst", MAX_THIRST).forGetter(RustPlayerData::thirst),
            Codec.FLOAT.optionalFieldOf("thirst_exhaustion", 0f).forGetter(RustPlayerData::thirstExhaustion),
            Codec.FLOAT.optionalFieldOf("hydration_saturation", 0f).forGetter(RustPlayerData::hydration)
    ).apply(instance, RustPlayerData::new));

    /** Data without hydration saturation. */
    public RustPlayerData(int thirst, float thirstExhaustion) {
        this(thirst, thirstExhaustion, 0f);
    }

    /** Data of a brand new player. Reads the config, so it must not be cached in a static field. */
    public static RustPlayerData initial() {
        return new RustPlayerData(RustConfig.get().thirst.startThirst, 0);
    }

    /** Data after dying. */
    public static RustPlayerData afterDeath() {
        return new RustPlayerData(RustConfig.get().thirst.respawnThirst, 0);
    }

    /** The values the client displays. Only a change in these is sent to the client. */
    public DisplayedStats displayed() {
        return new DisplayedStats(thirst);
    }

    public RustPlayerData withThirst(int thirst) {
        int clamped = Math.max(0, Math.min(thirst, MAX_THIRST));
        // Saturation can never be above thirst
        return new RustPlayerData(clamped, thirstExhaustion, Math.min(hydration, clamped));
    }

    public RustPlayerData withThirstExhaustion(float thirstExhaustion) {
        return new RustPlayerData(thirst, thirstExhaustion, hydration);
    }

    public RustPlayerData withHydration(float hydration) {
        return new RustPlayerData(thirst, thirstExhaustion, Math.max(0f, Math.min(hydration, thirst)));
    }
}
