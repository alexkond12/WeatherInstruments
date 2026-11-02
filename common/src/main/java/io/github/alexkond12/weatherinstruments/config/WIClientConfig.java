package io.github.alexkond12.weatherinstruments.config;

import java.nio.file.Path;
import java.util.function.Consumer;

/** Client-only options, file {@code config/weatherinstruments-client.json} (SPEC.md section 10). */
public final class WIClientConfig implements ConfigFile.Validated {
    public static final String FILE_NAME = "weatherinstruments-client.json";

    private static volatile WIClientConfig current = new WIClientConfig();

    /** {@code false}: every instrument shows its final state without movement. */
    public boolean animations = true;
    /** Instruments farther away than this (blocks) are not animated. */
    public int animationDistance = 32;
    public StormGlass stormGlass = new StormGlass();

    public static final class StormGlass {
        /** Scales the number of floating particles in the storm glass. */
        public float particleMultiplier = 1.0F;
    }

    public static WIClientConfig get() {
        return current;
    }

    /** Loads (or creates) the file in the given config folder; called by every loader's client entry point. */
    public static void load(Path configDir) {
        current = ConfigFile.load(configDir.resolve(FILE_NAME), WIClientConfig.class, WIClientConfig::new);
    }

    @Override
    public void validate(Consumer<String> warn) {
        animationDistance = ConfigFile.clamp(animationDistance, 8, 128, "animationDistance", warn);
        stormGlass = ConfigFile.orDefault(stormGlass, StormGlass::new);
        stormGlass.particleMultiplier = ConfigFile.clamp(stormGlass.particleMultiplier, 0.0F, 2.0F, "stormGlass.particleMultiplier", warn);
    }
}
