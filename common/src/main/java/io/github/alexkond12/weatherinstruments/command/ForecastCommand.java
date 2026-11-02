package io.github.alexkond12.weatherinstruments.command;

import com.mojang.brigadier.CommandDispatcher;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import io.github.alexkond12.weatherinstruments.weather.Forecast;
import io.github.alexkond12.weatherinstruments.weather.ForecastCalculator;
import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

/**
 * {@code /weatherinstruments forecast} (operators only): prints the weather counters of the current
 * dimension and what every barometer stage and the storm glass would show (SPEC.md 12.1).
 * Registered by every loader through {@link #register}.
 */
public final class ForecastCommand {
    private static final int TICKS_PER_SECOND = 20;

    private ForecastCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(WeatherInstruments.MOD_ID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("forecast").executes(context -> run(context.getSource()))));
    }

    private static int run(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        String dimension = level.dimension().identifier().toString();
        source.sendSuccess(() -> Component.translatable(LangKeys.COMMAND_FORECAST_HEADER, dimension), false);
        if (!WeatherReader.hasWeather(level)) {
            source.sendSuccess(() -> Component.translatable(LangKeys.NO_WEATHER), false);
            return 0;
        }

        WeatherSnapshot snapshot = WeatherReader.read(level);
        int perTick = snapshot.stepsPerTick();
        source.sendSuccess(() -> Component.translatable(LangKeys.COMMAND_FORECAST_COUNTERS,
                exactTime(snapshot.rainTime() / perTick),
                exactTime(snapshot.thunderTime() / perTick),
                exactTime(snapshot.clearWeatherTime() / perTick)), false);
        if (!snapshot.cycleEnabled()) {
            source.sendSuccess(() -> Component.translatable(LangKeys.COMMAND_FORECAST_DISABLED), false);
        }

        WIConfig config = WIConfig.get();
        for (int stage = 0; stage < WIConfig.STAGES; stage++) {
            int horizon = config.barometerHorizon(stage);
            sendStage(source, Component.translatable(LangKeys.barometer(stage)), horizon, snapshot);
        }
        sendStage(source, Component.translatable(LangKeys.BLOCK_STORM_GLASS), config.stormGlass.horizonTicks, snapshot);
        return 1;
    }

    private static void sendStage(CommandSourceStack source, Component name, int horizon, WeatherSnapshot snapshot) {
        Forecast forecast = ForecastCalculator.forecast(snapshot, horizon);
        source.sendSuccess(() -> Component.translatable(LangKeys.COMMAND_FORECAST_STAGE,
                name, approximateTime(horizon), describe(forecast)), false);
    }

    /** "Rain in ~3 min" or "No change expected". */
    public static Component describe(Forecast forecast) {
        if (!forecast.hasChange()) {
            return Component.translatable(LangKeys.FORECAST_NONE);
        }
        return Component.translatable(LangKeys.FORECAST,
                Component.translatable(LangKeys.weather(forecast.target())), approximateTime(forecast.ticksUntil()));
    }

    /** Whole minutes from one minute on, otherwise seconds: "3 min", "40 s". */
    public static Component approximateTime(int ticks) {
        int seconds = Math.max(0, ticks) / TICKS_PER_SECOND;
        if (seconds >= 60) {
            return Component.translatable(LangKeys.TIME_MINUTES, Math.round(seconds / 60.0F));
        }
        return Component.translatable(LangKeys.TIME_SECONDS, seconds);
    }

    /** Minutes and seconds: "12 min 5 s", "40 s". */
    public static Component exactTime(int ticks) {
        int seconds = Math.max(0, ticks) / TICKS_PER_SECOND;
        MutableComponent text = Component.empty();
        if (seconds >= 60) {
            text.append(Component.translatable(LangKeys.TIME_MINUTES, seconds / 60));
            if (seconds % 60 == 0) {
                return text;
            }
            text.append(" ");
        }
        return text.append(Component.translatable(LangKeys.TIME_SECONDS, seconds % 60));
    }
}
