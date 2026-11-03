package io.github.alexkond12.weatherinstruments.world;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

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

    /**
     * An instrument is sheltered if anything that stops rain is above it. Uses the
     * {@code MOTION_BLOCKING} height map like vanilla rain ({@code Level#precipitationAt}) instead of
     * {@code canSeeSky}, which reads sky light: light under a new roof is only updated a few ticks
     * later, and glass would not count as a roof.
     */
    public static boolean openToSky(Level level, BlockPos pos) {
        // The instrument itself is in the height map, so with nothing above it the top is pos.y + 1.
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY() + 1;
    }
}
