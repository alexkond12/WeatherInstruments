package io.github.alexkond12.weatherinstruments.world;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.weather.Temperature;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/**
 * Thermometer reading at a position (SPEC.md 4.3), the same on server and client.
 *
 * <p>The vanilla height correction ({@code Biome#getHeightAdjustedTemperature}) is private. It is
 * repeated here without its small noise term (the noise class differs between 26.1 and 26.3, and it
 * moves the result by about 0.01, well below one thermometer step), and without the private
 * frozen-ocean modifier.</p>
 */
public final class WorldTemperature {
    private WorldTemperature() {
    }

    /** Normalized temperature 0..1 at the instrument. */
    public static float at(Level level, BlockPos pos) {
        Biome biome = level.getBiome(pos).value();
        float raw = heightAdjusted(biome.getBaseTemperature(), pos.getY(), level.getSeaLevel());
        WIConfig.Thermometer config = WIConfig.get().thermometer;
        return Temperature.normalize(raw, weatherAt(level, pos), config.rainOffset, config.stormOffset);
    }

    /** Vanilla: above sea level + 17 it gets colder by 0.05 per 40 blocks. */
    static float heightAdjusted(float baseTemperature, int y, int seaLevel) {
        int snowLevel = seaLevel + 17;
        return y > snowLevel ? baseTemperature - (y - snowLevel) * 0.05F / 40.0F : baseTemperature;
    }

    /** Rain or snow falling on the instrument cools it; sheltered or dry biomes stay {@code CLEAR}. */
    private static WeatherKind weatherAt(Level level, BlockPos pos) {
        if (level.precipitationAt(pos.above()) == Biome.Precipitation.NONE) {
            return WeatherKind.CLEAR;
        }
        return level.isThundering() ? WeatherKind.STORM : WeatherKind.RAIN;
    }
}
