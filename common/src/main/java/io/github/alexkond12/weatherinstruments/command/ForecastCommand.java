package io.github.alexkond12.weatherinstruments.command;

import com.mojang.brigadier.CommandDispatcher;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

/**
 * {@code /weatherinstruments forecast} (operators only): prints the weather counters of the current
 * dimension (SPEC.md 12.1; the per-instrument forecasts were dropped at the author's request).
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
        return 1;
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
