package io.github.alexkond12.weatherinstruments.weather;

/**
 * Deterministic wind (SPEC.md 4.2): the same inputs give the same wind on the server and on
 * every client, so the wind never has to be sent over the network.
 */
public final class WindModel {
    private static final double TWO_PI = Math.PI * 2.0;

    /** Base wind strength for clear weather, rain and thunderstorms (config {@code wind.*}). */
    public record Strengths(float clear, float rain, float storm) {
        public static final Strengths DEFAULT = new Strengths(0.22F, 0.60F, 0.95F);
    }

    private WindModel() {
    }

    /**
     * @param time         game time in ticks (plus partial tick on the client)
     * @param salt         per-dimension salt, see {@link #salt(String)}
     * @param rainLevel    smooth vanilla rain level 0..1
     * @param thunderLevel smooth vanilla thunder level 0..1
     * @param y            height of the instrument
     * @param seaLevel     sea level of the dimension
     * @param strengths    base strengths from the config
     */
    public static Wind sample(double time, long salt, float rainLevel, float thunderLevel, int y, int seaLevel,
                              Strengths strengths) {
        double direction = base(salt)
                + 0.9 * Math.sin(TWO_PI * time / 36000.0 + phase(salt, 1))
                + 0.5 * Math.sin(TWO_PI * time / 9000.0 + phase(salt, 2))
                // SPEC.md 4.2 has 0.25 here; about half of it, the vane swung too far in thunderstorms.
                + thunderLevel * 0.12 * Math.sin(TWO_PI * time / 600.0 + phase(salt, 3));
        double gusts = 1.0 + 0.6 * thunderLevel;
        double strength = clamp(baseStrength(rainLevel, thunderLevel, strengths)
                + 0.07 * Math.sin(TWO_PI * time / 160.0 + phase(salt, 4))
                + 0.05 * gusts * Math.sin(TWO_PI * time / 60.0 + phase(salt, 1) * 2.0), 0.0, 1.0);
        return new Wind((float) direction, (float) clamp(strength * altitudeFactor(y, seaLevel), 0.0, 1.0));
    }

    /** Strength without gusts at the given height ({@code W·a} in the spec), used by the wind sock signal. */
    public static float steadyStrength(float rainLevel, float thunderLevel, int y, int seaLevel, Strengths strengths) {
        return (float) clamp(baseStrength(rainLevel, thunderLevel, strengths) * altitudeFactor(y, seaLevel), 0.0, 1.0);
    }

    /** A stable salt for a dimension id such as {@code minecraft:overworld}. */
    public static long salt(String dimensionId) {
        return dimensionId.hashCode();
    }

    private static double baseStrength(float rainLevel, float thunderLevel, Strengths s) {
        return s.clear() + (s.rain() - s.clear()) * rainLevel + (s.storm() - s.rain()) * thunderLevel;
    }

    private static double altitudeFactor(int y, int seaLevel) {
        return clamp(0.6 + (y - seaLevel) / 80.0, 0.3, 1.4);
    }

    /** Base direction (k = 0) and phases (k = 1..4) taken from 10-bit slices of the salt. */
    private static double phase(long salt, int k) {
        return ((salt >> (k * 10)) & 1023) / 1023.0 * TWO_PI;
    }

    private static double base(long salt) {
        return phase(salt, 0);
    }

    private static double clamp(double v, double min, double max) {
        return v < min ? min : Math.min(v, max);
    }
}
