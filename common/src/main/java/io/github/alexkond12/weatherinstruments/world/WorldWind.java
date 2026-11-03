package io.github.alexkond12.weatherinstruments.world;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.weather.Wind;
import io.github.alexkond12.weatherinstruments.weather.WindModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Wind at an instrument (SPEC.md 4.2): the deterministic {@link WindModel} fed with the level's time,
 * rain and thunder levels. Gives the same result on the server and on every client.
 */
public final class WorldWind {
    private WorldWind() {
    }

    /**
     * Wind at {@code pos}, or {@link Wind#CALM} in dimensions without wind. Shelter is not applied here:
     * see {@link Exposure#openToSky}.
     *
     * @param partialTick fraction of the current tick (0 on the server)
     */
    public static Wind at(Level level, BlockPos pos, float partialTick) {
        if (!Exposure.dimensionHasWind(level)) {
            return Wind.CALM;
        }
        return WindModel.sample(level.getGameTime() + (double) partialTick, salt(level),
                level.getRainLevel(partialTick), level.getThunderLevel(partialTick), pos.getY(), level.getSeaLevel(),
                WIConfig.get().wind.strengths());
    }

    /** Wind strength without gusts ({@code W·a}), 0 in dimensions without wind. */
    public static float steadyStrength(Level level, BlockPos pos, float partialTick) {
        if (!Exposure.dimensionHasWind(level)) {
            return 0.0F;
        }
        return WindModel.steadyStrength(level.getRainLevel(partialTick), level.getThunderLevel(partialTick), pos.getY(),
                level.getSeaLevel(), WIConfig.get().wind.strengths());
    }

    private static long salt(Level level) {
        return WindModel.salt(level.dimension().identifier().toString());
    }
}
