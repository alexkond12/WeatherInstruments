package io.github.alexkond12.weatherinstruments.block;

/**
 * Copper stages of the copper instruments and the block ids that belong to them (SPEC.md 4.4).
 * Pure logic: stage 0 = unaffected, 1 = exposed, 2 = weathered, 3 = oxidized.
 *
 * <p>Besides the look, the stage changes how some instruments work (the author's choice): the
 * barometer and the storm glass see less far ahead (config), the anemometer spins slower and the
 * weather vane turns slower. Their comparator outputs stay true measurements.</p>
 */
public final class CopperAging {
    public static final int UNAFFECTED = 0;
    public static final int OXIDIZED = 3;
    public static final int STAGES = 4;

    private static final String[] STAGE_NAMES = {"unaffected", "exposed", "weathered", "oxidized"};
    private static final String[] ID_PREFIXES = {"", "exposed_", "weathered_", "oxidized_"};

    private CopperAging() {
    }

    /** The next stage when the copper ages, or -1 if it is already fully oxidized. */
    public static int next(int stage) {
        return stage < OXIDIZED ? stage + 1 : -1;
    }

    /** The stage after scraping with an axe, or -1 if there is no patina to scrape off. */
    public static int previous(int stage) {
        return stage > UNAFFECTED ? stage - 1 : -1;
    }

    /** Vanilla name of the stage ({@code WeatheringCopper.WeatherState}), e.g. {@code exposed}. */
    public static String stageName(int stage) {
        return STAGE_NAMES[stage];
    }

    /** Animation speed of the anemometer cups per stage (rust slows the bearing). */
    private static final float[] ANEMOMETER_SPEED = {1.0F, 0.8F, 0.6F, 0.4F};
    /** How fast the weather vane turns into the wind per stage, relative to fresh copper. */
    private static final float[] VANE_TURN_SPEED = {1.0F, 0.7F, 0.45F, 0.25F};

    /** Block id of an instrument variant, e.g. {@code waxed_weathered_barometer} for ("barometer", 2, true). */
    public static String id(String instrument, int stage, boolean waxed) {
        return (waxed ? "waxed_" : "") + ID_PREFIXES[stage] + instrument;
    }

    /** Block id of a barometer, e.g. {@code waxed_weathered_barometer}. */
    public static String barometerId(int stage, boolean waxed) {
        return id("barometer", stage, waxed);
    }

    public static float anemometerSpeed(int stage) {
        return ANEMOMETER_SPEED[clampStage(stage)];
    }

    public static float vaneTurnSpeed(int stage) {
        return VANE_TURN_SPEED[clampStage(stage)];
    }

    private static int clampStage(int stage) {
        return Math.max(UNAFFECTED, Math.min(OXIDIZED, stage));
    }
}
