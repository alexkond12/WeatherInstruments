package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import io.github.alexkond12.weatherinstruments.weather.Forecast;
import io.github.alexkond12.weatherinstruments.weather.ForecastCalculator;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.WeatherData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Game test scenarios (SPEC.md 14.3), shared by every loader.
 *
 * <p>Each scenario is a test function registered under {@code weatherinstruments:<name>} in the
 * {@code minecraft:test_function} registry by the loader's game test bootstrap. The tests themselves
 * are data: {@code data/weatherinstruments/test_instance/<name>.json} names the function, the arena
 * ({@code weatherinstruments:empty7}) and the environment.</p>
 *
 * <p>The weather is shared by the whole server, so every test that changes it has an environment of
 * its own ({@code test_environment/weather/<name>.json}). The game runs one batch per environment
 * and the batches one after another, so weather tests never overlap.</p>
 */
public final class WIGameTests {
    /** Test functions by path, in registration order. */
    public static final Map<String, Consumer<GameTestHelper>> FUNCTIONS = new LinkedHashMap<>();

    static {
        FUNCTIONS.put("forecast_matches_game", WIGameTests::forecastMatchesGame);
        FUNCTIONS.put("clear_weather_ends_in_storm", WIGameTests::clearWeatherEndsInStorm);
        FUNCTIONS.put("disabled_cycle_never_changes", WIGameTests::disabledCycleNeverChanges);
        FUNCTIONS.put("forecast_command_prints_counters", WIGameTests::forecastCommandPrintsCounters);
        BarometerGameTests.register(FUNCTIONS);
        InstrumentGameTests.register(FUNCTIONS);
    }

    private WIGameTests() {
    }

    /** Called by every loader with its way of registering a test function. */
    public static void registerAll(BiConsumer<String, Consumer<GameTestHelper>> registry) {
        FUNCTIONS.forEach(registry);
        WeatherInstruments.LOGGER.info("Registered {} game test functions", FUNCTIONS.size());
    }

    // ---- Weather (each in its own environment, see the class comment) ----------------------

    /**
     * Sets the counters so that rain starts in 40 ticks and thunder in 100, then checks that the
     * calculator predicts exactly the tick on which the game really starts the rain and the storm.
     */
    private static void forecastMatchesGame(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WeatherData data = level.getServer().getWeatherData();
        data.setClearWeatherTime(0);
        data.setRaining(false);
        data.setThundering(false);
        data.setRainTime(40);
        data.setThunderTime(100);

        Forecast first = ForecastCalculator.forecast(WeatherReader.read(level), 24000);
        expect(helper, new Forecast(WeatherKind.CLEAR, WeatherKind.RAIN, 40), first, "forecast before the rain");
        watch(helper, first, () -> {
            // Rain has started: the next known change is the storm, 60 ticks later.
            Forecast second = ForecastCalculator.forecast(WeatherReader.read(level), 24000);
            expect(helper, new Forecast(WeatherKind.RAIN, WeatherKind.STORM, 60), second, "forecast during the rain");
            watch(helper, second, () -> finish(helper));
        });
    }

    /**
     * {@code /weather clear 30}: the game holds both counters at 1 while forced clear weather lasts,
     * so a thunderstorm starts right after it. The barometer must predict exactly that.
     */
    private static void clearWeatherEndsInStorm(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getServer().setWeatherParameters(30, 0, false, false);
        Forecast forecast = ForecastCalculator.forecast(WeatherReader.read(level), 24000);
        expect(helper, new Forecast(WeatherKind.CLEAR, WeatherKind.STORM, 31), forecast, "forecast after /weather clear 30");
        watch(helper, forecast, () -> finish(helper));
    }

    /** With the weather cycle game rule off (the default of the test server) nothing changes. */
    private static void disabledCycleNeverChanges(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WeatherData data = level.getServer().getWeatherData();
        data.setClearWeatherTime(0);
        data.setRaining(false);
        data.setThundering(false);
        data.setRainTime(5);
        data.setThunderTime(5);
        WeatherSnapshot snapshot = WeatherReader.read(level);
        if (snapshot.cycleEnabled()) {
            helper.fail("the weather cycle game rule should be off in this test environment");
            return;
        }
        expect(helper, Forecast.noChange(WeatherKind.CLEAR), ForecastCalculator.forecast(snapshot, 24000), "forecast");
        helper.runAfterDelay(20, () -> {
            if (data.isRaining() || data.getRainTime() != 5) {
                helper.fail("weather changed although the cycle is off: raining=" + data.isRaining() + ", rainTime=" + data.getRainTime());
                return;
            }
            finish(helper);
        });
    }

    /**
     * Runs {@code /weatherinstruments forecast} like an operator and checks that it prints the game's
     * own counters (2 min, 3 min 5 s, 0 s), the disabled cycle and one line per barometer stage and storm glass.
     */
    private static void forecastCommandPrintsCounters(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WeatherData data = level.getServer().getWeatherData();
        data.setClearWeatherTime(0);
        data.setRaining(false);
        data.setThundering(false);
        data.setRainTime(2400);
        data.setThunderTime(3700);

        List<Component> lines = new ArrayList<>();
        CommandSource capture = new CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                lines.add(message);
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        };
        CommandSourceStack source = level.getServer().createCommandSourceStack().withSource(capture).withLevel(level);
        level.getServer().getCommands().performPrefixedCommand(source, WeatherInstruments.MOD_ID + " forecast");

        Component counters = Component.translatable(LangKeys.COMMAND_FORECAST_COUNTERS,
                ForecastCommand.exactTime(2400), ForecastCommand.exactTime(3700), ForecastCommand.exactTime(0));
        int stages = WIConfig.STAGES + 1;
        if (lines.size() != 3 + stages) {
            helper.fail("expected " + (3 + stages) + " lines, got " + lines.size() + ": " + lines);
        } else if (!lines.get(1).equals(counters)) {
            helper.fail("counters line " + lines.get(1) + " differs from " + counters);
        } else if (!lines.get(2).equals(Component.translatable(LangKeys.COMMAND_FORECAST_DISABLED))) {
            helper.fail("expected the 'cycle disabled' line, got " + lines.get(2));
        } else {
            WeatherInstruments.LOGGER.info("Game test: forecast command printed {}", lines.get(1));
            finish(helper);
        }
    }

    // ---- Helpers ------------------------------------------------------------------------------

    /**
     * Counts ticks until the visible weather changes and checks it against the forecast,
     * then runs {@code next}.
     */
    private static void watch(GameTestHelper helper, Forecast forecast, Runnable next) {
        ServerLevel level = helper.getLevel();
        WeatherData data = level.getServer().getWeatherData();
        long start = level.getGameTime();
        WeatherKind before = forecast.current();
        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0]) {
                return;
            }
            WeatherKind now = WeatherKind.of(data.isRaining(), data.isThundering());
            if (now == before) {
                return;
            }
            done[0] = true;
            long ticks = level.getGameTime() - start;
            WeatherInstruments.LOGGER.info("Game test: weather changed {} -> {} after {} ticks, forecast said {} after {}",
                    before, now, ticks, forecast.target(), forecast.ticksUntil());
            if (now != forecast.target() || ticks != forecast.ticksUntil()) {
                helper.fail("weather changed to " + now + " after " + ticks + " ticks, forecast was "
                        + forecast.target() + " after " + forecast.ticksUntil());
                return;
            }
            next.run();
        });
    }

    private static void expect(GameTestHelper helper, Forecast expected, Forecast actual, String what) {
        if (!expected.equals(actual)) {
            helper.fail(what + ": expected " + expected + ", got " + actual);
        }
    }

    /** Leaves clear weather behind for the next test and passes. */
    private static void finish(GameTestHelper helper) {
        helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
        helper.succeed();
    }
}
