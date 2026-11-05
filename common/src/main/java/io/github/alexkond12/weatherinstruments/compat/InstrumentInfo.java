package io.github.alexkond12.weatherinstruments.compat;

import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic;
import io.github.alexkond12.weatherinstruments.block.entity.AnemometerBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.BarometerBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.StormGlassBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.ThermometerBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WeatherVaneBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WindSockBlockEntity;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import io.github.alexkond12.weatherinstruments.weather.Temperature;
import io.github.alexkond12.weatherinstruments.weather.Wind;
import io.github.alexkond12.weatherinstruments.world.Exposure;
import io.github.alexkond12.weatherinstruments.world.WorldTemperature;
import io.github.alexkond12.weatherinstruments.world.WorldWind;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * The lines tooltip mods (Jade, WTHIT) show for an instrument the player looks at (SPEC.md 12.2).
 * Computed on the client from what the block entities already sync and from the deterministic
 * wind and temperature, like the renderers do: no extra packets.
 */
public final class InstrumentInfo {
    private InstrumentInfo() {
    }

    /** Tooltip lines for {@code blockEntity}, empty if it is not an instrument. */
    public static List<Component> lines(BlockEntity blockEntity) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return List.of();
        }
        return switch (blockEntity) {
            case BarometerBlockEntity barometer -> barometer(barometer, level);
            case StormGlassBlockEntity glass -> List.of(Component.translatable(LangKeys.JADE_COMING,
                    Component.translatable(LangKeys.weather(glass.shown()))));
            case WeatherVaneBlockEntity vane -> Exposure.openToSky(level, vane.getBlockPos())
                    ? List.of(Component.translatable(LangKeys.JADE_WIND_FROM, direction(level, vane.getBlockPos())))
                    : List.of(noSky());
            case AnemometerBlockEntity anemometer -> Exposure.openToSky(level, anemometer.getBlockPos())
                    ? List.of(Component.translatable(LangKeys.JADE_WIND_STRENGTH,
                    Signals.anemometer(WorldWind.at(level, anemometer.getBlockPos(), 0.0F).strength())))
                    : List.of(noSky());
            case WindSockBlockEntity sock -> Exposure.openToSky(level, sock.getBlockPos())
                    ? List.of(Component.translatable(LangKeys.JADE_WIND,
                    direction(level, sock.getBlockPos()),
                    Signals.windSock(WorldWind.steadyStrength(level, sock.getBlockPos(), 0.0F))))
                    : List.of(noSky());
            case RainGaugeBlockEntity gauge -> gauge.waterLevel() == 0
                    ? List.of(Component.translatable(LangKeys.JADE_LEVEL, 0))
                    : List.of(Component.translatable(LangKeys.JADE_LEVEL, gauge.waterLevel()),
                    Component.translatable(gauge.contents() == RainGaugeLogic.Contents.SNOW
                            ? LangKeys.JADE_CONTENTS_SNOW : LangKeys.JADE_CONTENTS_WATER));
            case ThermometerBlockEntity thermometer -> List.of(Component.translatable(LangKeys.JADE_TEMPERATURE,
                    Component.translatable(LangKeys.temperature(
                            Temperature.word(WorldTemperature.at(level, thermometer.getBlockPos()))))));
            default -> List.of();
        };
    }

    /** The forecast: "Rain in ~3 min" or "No change expected". */
    private static List<Component> barometer(BarometerBlockEntity barometer, Level level) {
        if (barometer.reading().noWeather()) {
            return List.of(Component.translatable(LangKeys.NO_WEATHER));
        }
        int ticks = barometer.ticksUntil(level.getGameTime());
        return List.of(ticks < 0
                ? Component.translatable(LangKeys.FORECAST_NONE)
                : Component.translatable(LangKeys.FORECAST, Component.translatable(LangKeys.weather(barometer.reading().target())),
                ForecastCommand.approximateTime(ticks)));
    }

    /**
     * Where the wind comes from, as one of 8 directions ("North-West"). The comparator signal of the
     * weather vane has 16 points; for reading, the author preferred the simpler 8.
     */
    private static Component direction(Level level, BlockPos pos) {
        float bearing = Wind.bearingDegrees(WorldWind.at(level, pos, 0.0F).directionRad());
        return Component.translatable(LangKeys.direction(Math.round(bearing / 45.0F)));
    }

    private static Component noSky() {
        return Component.translatable(LangKeys.JADE_NO_SKY);
    }
}
