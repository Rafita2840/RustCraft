package net.rafa.rustcraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.rafa.rustcraft.RustCraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Balance values and switches, stored in {@code config/rustcraft.json}.
 * <p>
 * The file is created with the defaults on first start and rewritten after every load, so options added in
 * later versions appear in it automatically. A broken file is never overwritten: the defaults are used and
 * the error is logged. Values are read on the server (the integrated server in single player);
 * the ones a client needs are sent by {@link ConfigSync}.
 * <p>
 * Per-world on/off switches are game rules instead, see {@link ModGameRules}.
 */
public final class RustConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static RustConfig instance = new RustConfig();

    public Thirst thirst = new Thirst();
    public Drinking drinking = new Drinking();
    public Gamma gamma = new Gamma();

    public static final class Thirst {
        /** Thirst of a brand new player (0 to 20). */
        public int startThirst = 20;
        /** Thirst after dying (0 to 20). */
        public int respawnThirst = 10;
        /** Every tick adds drain to a hidden counter. Each time it reaches this, thirst drops by 1. */
        public int exhaustionLimit = 5000;
        /** Drain per tick while standing still. */
        public int idleDrain = 1;
        /** Extra drain per tick while moving (walking, sneaking, swimming; not while riding). */
        public int walkDrain = 2;
        /** Extra drain per tick while sprinting and moving (on top of walkDrain). */
        public int runDrain = 7;
        /** Extra drain on a tick where the player jumped. */
        public int jumpDrain = 2;
        /** Highest drain per tick before multipliers (idle + walk + run + jump = 12 with the defaults). */
        public int maxDrainPerTick = 12;
        /** Biomes warmer than this count as hot (desert, savanna and badlands are 2.0; plains is 0.8). */
        public float hotBiomeTemperature = 1.0f;
        /** Drain multiplier in hot biomes. */
        public float hotBiomeMultiplier = 1.5f;
        /** Drain multiplier in ultrawarm dimensions (the Nether). Used instead of the hot biome one, not on top of it. */
        public float netherMultiplier = 2.0f;
        /** Damage dealt while thirst is 0, once every {@code dehydrationDamageInterval} ticks. */
        public float dehydrationDamage = 1.0f;
        /** Ticks between two dehydration hits (80 = 4 s, the same as vanilla starvation). */
        public int dehydrationDamageInterval = 80;
    }

    public static final class Drinking {
        /** Thirst restored by one sip of fresh water (2 = one droplet). */
        public int freshThirst = 2;
        /** Hydration saturation added by one sip of fresh water. */
        public float freshSaturation = 0f;
        /** Thirst restored by one sip of purified water. */
        public int purifiedThirst = 2;
        /** Hydration saturation added by one sip of purified water: it keeps the bar from dropping for longer. */
        public float purifiedSaturation = 2f;
        /** Thirst restored by one sip of salt water. */
        public int saltThirst = 1;
        /** Exhaustion added by one sip of salt water. With the default limit of 5000 this costs 2 thirst for 1 gained, so a sip is a net loss. Each whole limit costs one thirst, the rest is dropped. */
        public float saltExhaustion = 10000f;
        /** Ticks between two sips taken straight from the world (sneak + right-click on water with an empty hand). */
        public int worldSipCooldownTicks = 10;
        /** Sips in a bottle. */
        public int bottleSips = 4;
        /** Sips in a jug. */
        public int jugSips = 10;
    }

    public static final class Gamma {
        /** Limit how bright players can make the game, so nights and caves stay dark. Their own setting is not changed. */
        public boolean forceLow = true;
        /** Highest gamma allowed while {@code forceLow} is on (0.0 = "Moody" to 1.0 = "Bright"; vanilla starts at 0.5). */
        public float maxGamma = 0f;
    }

    public static RustConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(RustCraft.MOD_ID + ".json");
    }

    /**
     * Reads the file (creating it if missing).
     *
     * @return false if the file could not be read; the previous values stay active in that case
     */
    public static boolean load() {
        Path path = file();
        RustConfig loaded;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                loaded = parse(reader);
            } catch (IOException | JsonParseException e) {
                RustCraft.LOGGER.error("Could not read {}, keeping the current values: {}", path, e.toString());
                return false;
            }
        } else {
            loaded = new RustConfig();
        }
        instance = loaded;
        save();
        return true;
    }

    /**
     * Turns file contents into a usable config: missing options keep their defaults and values are clamped.
     * Public so tests can use it without touching files.
     *
     * @throws JsonParseException if the text is not valid JSON
     */
    public static RustConfig parse(Reader reader) {
        RustConfig parsed = GSON.fromJson(reader, RustConfig.class);
        if (parsed == null) {
            parsed = new RustConfig();
        }
        // Sections missing from the file come back as null
        if (parsed.thirst == null) parsed.thirst = new Thirst();
        if (parsed.drinking == null) parsed.drinking = new Drinking();
        if (parsed.gamma == null) parsed.gamma = new Gamma();
        parsed.clamp();
        return parsed;
    }

    private static void save() {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            RustCraft.LOGGER.error("Could not write {}: {}", path, e.toString());
        }
    }

    /** Keeps hand-edited values in a range the game can handle. */
    private void clamp() {
        thirst.startThirst = Math.max(0, Math.min(thirst.startThirst, 20));
        thirst.respawnThirst = Math.max(0, Math.min(thirst.respawnThirst, 20));
        thirst.exhaustionLimit = Math.max(1, thirst.exhaustionLimit);
        thirst.idleDrain = Math.max(0, thirst.idleDrain);
        thirst.walkDrain = Math.max(0, thirst.walkDrain);
        thirst.runDrain = Math.max(0, thirst.runDrain);
        thirst.jumpDrain = Math.max(0, thirst.jumpDrain);
        thirst.maxDrainPerTick = Math.max(0, thirst.maxDrainPerTick);
        thirst.hotBiomeMultiplier = Math.max(0f, thirst.hotBiomeMultiplier);
        thirst.netherMultiplier = Math.max(0f, thirst.netherMultiplier);
        thirst.dehydrationDamage = Math.max(0f, thirst.dehydrationDamage);
        thirst.dehydrationDamageInterval = Math.max(1, thirst.dehydrationDamageInterval);
        drinking.freshThirst = Math.max(0, drinking.freshThirst);
        drinking.freshSaturation = Math.max(0f, drinking.freshSaturation);
        drinking.purifiedThirst = Math.max(0, drinking.purifiedThirst);
        drinking.purifiedSaturation = Math.max(0f, drinking.purifiedSaturation);
        drinking.saltThirst = Math.max(0, drinking.saltThirst);
        drinking.saltExhaustion = Math.max(0f, drinking.saltExhaustion);
        drinking.worldSipCooldownTicks = Math.max(1, drinking.worldSipCooldownTicks);
        drinking.bottleSips = Math.max(1, drinking.bottleSips);
        drinking.jugSips = Math.max(1, drinking.jugSips);
        gamma.maxGamma = Math.max(0f, Math.min(gamma.maxGamma, 1f));
    }
}
