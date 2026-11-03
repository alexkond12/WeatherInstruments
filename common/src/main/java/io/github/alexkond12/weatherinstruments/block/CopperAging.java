package io.github.alexkond12.weatherinstruments.block;

/**
 * Copper stages of the barometer and the block ids that belong to them (SPEC.md 4.4).
 * Pure logic: stage 0 = unaffected, 1 = exposed, 2 = weathered, 3 = oxidized.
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

    /** Block id of a barometer, e.g. {@code waxed_weathered_barometer}. */
    public static String barometerId(int stage, boolean waxed) {
        return (waxed ? "waxed_" : "") + ID_PREFIXES[stage] + "barometer";
    }
}
