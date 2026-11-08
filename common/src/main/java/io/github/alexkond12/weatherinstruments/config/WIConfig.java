package io.github.alexkond12.weatherinstruments.config;

import io.github.alexkond12.weatherinstruments.weather.WindModel;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Common/server options, file {@code config/weatherinstruments.json} (SPEC.md section 10).
 * The fields are the JSON keys; read the current values with {@link #get()}.
 */
public final class WIConfig implements ConfigFile.Validated {
    public static final String FILE_NAME = "weatherinstruments.json";
    /** Copper stages in the order of {@link Barometer#horizonTicks}: unaffected, exposed, weathered, oxidized. */
    public static final int STAGES = 4;

    private static volatile WIConfig current = new WIConfig();

    /** Set on copies made by {@link #overrideForTests}; not saved. */
    private transient boolean testMode;

    public int updateIntervalTicks = 20;
    public Barometer barometer = new Barometer();
    public StormGlass stormGlass = new StormGlass();
    public Oxidation oxidation = new Oxidation();
    public Wind wind = new Wind();
    public Thermometer thermometer = new Thermometer();
    public RainGauge rainGauge = new RainGauge();

    public static final class Barometer {
        public int[] horizonTicks = {24000, 14400, 7200, 2400};
    }

    public static final class StormGlass {
        /** Per copper stage like the barometer: unaffected, exposed, weathered, oxidized. */
        public int[] horizonTicks = {12000, 7200, 3600, 1200};
    }

    public static final class Oxidation {
        public boolean enabled = true;
        public float speedMultiplier = 1.0F;
    }

    public static final class Wind {
        public float clear = 0.22F;
        public float rain = 0.60F;
        public float storm = 0.95F;
        /** Dimension ids with wind; empty = every dimension with a sky and no ceiling. */
        public List<String> dimensions = new ArrayList<>();

        public WindModel.Strengths strengths() {
            return new WindModel.Strengths(clear, rain, storm);
        }
    }

    public static final class Thermometer {
        public float rainOffset = -0.08F;
        public float stormOffset = -0.12F;
    }

    public static final class RainGauge {
        public int fillTicksRain = 600;
        public int fillTicksStorm = 300;
        public int fillTicksSnow = 1200;
        public int evaporateTicksDay = 2400;
        public int evaporateTicksNight = 6000;
        public int evaporateTicksUltrawarm = 100;
        public boolean allowBuckets = true;
    }

    /** The values in effect. */
    public static WIConfig get() {
        return current;
    }

    /** Loads (or creates) the file in the given config folder; called once by every loader at start-up. */
    public static void load(Path configDir) {
        current = ConfigFile.load(configDir.resolve(FILE_NAME), WIConfig.class, WIConfig::new);
    }

    /**
     * Temporarily replaces the values, e.g. to speed up game tests. Close the result to restore them:
     * <pre>try (var ignored = WIConfig.overrideForTests(c -&gt; c.rainGauge.fillTicksRain = 1)) { ... }</pre>
     */
    public static TestOverride overrideForTests(Consumer<WIConfig> changes) {
        WIConfig previous = current;
        WIConfig changed = ConfigFile.copy(previous, WIConfig.class);
        changed.testMode = true;
        changes.accept(changed);
        changed.validate(message -> ConfigFile.LOGGER.warn("Test override: {}", message));
        current = changed;
        return () -> current = previous;
    }

    /** Restores the values replaced by {@link #overrideForTests}. */
    @FunctionalInterface
    public interface TestOverride extends AutoCloseable {
        @Override
        void close();
    }

    /** Forecast horizon of a storm glass copper stage (0 = unaffected .. 3 = oxidized). */
    public int stormGlassHorizon(int stage) {
        return stormGlass.horizonTicks[Math.max(0, Math.min(STAGES - 1, stage))];
    }

    /** Forecast horizon of a barometer copper stage (0 = unaffected .. 3 = oxidized). */
    public int barometerHorizon(int stage) {
        return barometer.horizonTicks[Math.max(0, Math.min(STAGES - 1, stage))];
    }

    @Override
    public void validate(Consumer<String> warn) {
        updateIntervalTicks = ConfigFile.clamp(updateIntervalTicks, 1, 200, "updateIntervalTicks", warn);

        barometer = ConfigFile.orDefault(barometer, Barometer::new);
        int[] defaults = new Barometer().horizonTicks;
        if (barometer.horizonTicks == null || barometer.horizonTicks.length != STAGES) {
            warn.accept("barometer.horizonTicks must list " + STAGES + " values, using the defaults");
            barometer.horizonTicks = defaults;
        }
        for (int i = 0; i < STAGES; i++) {
            barometer.horizonTicks[i] = ConfigFile.clamp(barometer.horizonTicks[i], 200, 72000, "barometer.horizonTicks[" + i + "]", warn);
        }

        stormGlass = ConfigFile.orDefault(stormGlass, StormGlass::new);
        if (stormGlass.horizonTicks == null || stormGlass.horizonTicks.length != STAGES) {
            warn.accept("stormGlass.horizonTicks must list " + STAGES + " values, using the defaults");
            stormGlass.horizonTicks = new StormGlass().horizonTicks;
        }
        for (int i = 0; i < STAGES; i++) {
            stormGlass.horizonTicks[i] = ConfigFile.clamp(stormGlass.horizonTicks[i], 200, 72000, "stormGlass.horizonTicks[" + i + "]", warn);
        }

        oxidation = ConfigFile.orDefault(oxidation, Oxidation::new);
        oxidation.speedMultiplier = ConfigFile.clamp(oxidation.speedMultiplier, 0.0F, 10.0F, "oxidation.speedMultiplier", warn);

        wind = ConfigFile.orDefault(wind, Wind::new);
        wind.clear = ConfigFile.clamp(wind.clear, 0.0F, 1.0F, "wind.clear", warn);
        wind.rain = ConfigFile.clamp(wind.rain, 0.0F, 1.0F, "wind.rain", warn);
        wind.storm = ConfigFile.clamp(wind.storm, 0.0F, 1.0F, "wind.storm", warn);
        wind.dimensions = new ArrayList<>(ConfigFile.orEmpty(wind.dimensions));

        thermometer = ConfigFile.orDefault(thermometer, Thermometer::new);
        thermometer.rainOffset = ConfigFile.clamp(thermometer.rainOffset, -1.0F, 1.0F, "thermometer.rainOffset", warn);
        thermometer.stormOffset = ConfigFile.clamp(thermometer.stormOffset, -1.0F, 1.0F, "thermometer.stormOffset", warn);

        rainGauge = ConfigFile.orDefault(rainGauge, RainGauge::new);
        rainGauge.fillTicksRain = ticks(rainGauge.fillTicksRain, "rainGauge.fillTicksRain", warn);
        rainGauge.fillTicksStorm = ticks(rainGauge.fillTicksStorm, "rainGauge.fillTicksStorm", warn);
        rainGauge.fillTicksSnow = ticks(rainGauge.fillTicksSnow, "rainGauge.fillTicksSnow", warn);
        rainGauge.evaporateTicksDay = ticks(rainGauge.evaporateTicksDay, "rainGauge.evaporateTicksDay", warn);
        rainGauge.evaporateTicksNight = ticks(rainGauge.evaporateTicksNight, "rainGauge.evaporateTicksNight", warn);
        rainGauge.evaporateTicksUltrawarm = ticks(rainGauge.evaporateTicksUltrawarm, "rainGauge.evaporateTicksUltrawarm", warn);
    }

    /**
     * Rain gauge timings: 20..72000 in the file. Test overrides may go down to 1 tick
     * (SPEC.md 14.3), so the lower bound is only enforced for values read from disk.
     */
    private int ticks(int value, String name, Consumer<String> warn) {
        return ConfigFile.clamp(value, testMode ? 1 : 20, 72000, name, warn);
    }
}
