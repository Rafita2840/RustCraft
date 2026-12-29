package net.rafa.rustcraft.util;

/** How the server's gamma limit applies to a player's own setting, as a plain function so it can be tested without a client. */
public final class GammaLimit {
    private GammaLimit() {}

    /**
     * The gamma to draw with. The limit only ever lowers the player's setting, never raises it.
     *
     * @param forced   the server's {@code gamma.forceLow}
     * @param maxGamma the server's {@code gamma.maxGamma} (0.0 = "Moody", 1.0 = "Bright")
     * @param ownGamma the player's own setting
     */
    public static float apply(boolean forced, float maxGamma, float ownGamma) {
        return forced ? Math.min(ownGamma, maxGamma) : ownGamma;
    }
}
