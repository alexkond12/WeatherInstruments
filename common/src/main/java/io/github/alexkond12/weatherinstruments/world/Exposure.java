package io.github.alexkond12.weatherinstruments.world;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

/** Whether an instrument feels the wind and the weather at its position (SPEC.md 4.2). */
public final class Exposure {
    private Exposure() {
    }

    /**
     * Wind exists in dimensions with sky light and no ceiling, unless the config lists the
     * dimensions explicitly ({@code wind.dimensions}).
     */
    public static boolean dimensionHasWind(Level level) {
        List<String> listed = WIConfig.get().wind.dimensions;
        if (!listed.isEmpty()) {
            return listed.contains(level.dimension().identifier().toString());
        }
        return level.canHaveWeather();
    }

    /** An instrument is sheltered unless the block above its top can see the sky. */
    public static boolean openToSky(Level level, BlockPos pos) {
        return level.canSeeSky(pos.above());
    }
}
