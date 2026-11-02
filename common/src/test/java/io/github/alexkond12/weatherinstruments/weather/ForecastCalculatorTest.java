package io.github.alexkond12.weatherinstruments.weather;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.github.alexkond12.weatherinstruments.weather.WeatherKind.CLEAR;
import static io.github.alexkond12.weatherinstruments.weather.WeatherKind.RAIN;
import static io.github.alexkond12.weatherinstruments.weather.WeatherKind.STORM;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ForecastCalculatorTest {
    private static final int DAY = 24000;

    private static WeatherSnapshot clear(int rainTime, int thunderTime) {
        return WeatherSnapshot.of(false, false, rainTime, thunderTime, 0, true);
    }

    @Test
    void clearThenRainWithinHorizon() {
        assertEquals(new Forecast(CLEAR, RAIN, 5000), ForecastCalculator.forecast(clear(5000, 90000), DAY));
    }

    @Test
    void clearThenRainBeyondHorizon() {
        assertEquals(Forecast.noChange(CLEAR), ForecastCalculator.forecast(clear(5000, 90000), 2400));
    }

    @Test
    void thunderFlipDuringClearWeatherIsInvisibleUntilRainStarts() {
        // Thunder flag turns on at 1000 (invisible), rain starts at 3000: the next visible weather is a storm.
        assertEquals(new Forecast(CLEAR, STORM, 3000), ForecastCalculator.forecast(clear(3000, 1000), DAY));
    }

    @Test
    void rainAndThunderFlipOnTheSameTick() {
        assertEquals(new Forecast(CLEAR, STORM, 2000), ForecastCalculator.forecast(clear(2000, 2000), DAY));
    }

    @Test
    void thunderEndsBeforeRain() {
        WeatherSnapshot storm = WeatherSnapshot.of(true, true, 9000, 4000, 0, true);
        assertEquals(new Forecast(STORM, RAIN, 4000), ForecastCalculator.forecast(storm, DAY));
    }

    @Test
    void rainEnds() {
        WeatherSnapshot rain = WeatherSnapshot.of(true, false, 7000, 50000, 0, true);
        assertEquals(new Forecast(RAIN, CLEAR, 7000), ForecastCalculator.forecast(rain, DAY));
    }

    @Test
    void stormEndsWhenRainEndsFirst() {
        WeatherSnapshot storm = WeatherSnapshot.of(true, true, 3000, 8000, 0, true);
        assertEquals(new Forecast(STORM, CLEAR, 3000), ForecastCalculator.forecast(storm, DAY));
    }

    @Test
    void disabledCycleNeverChanges() {
        WeatherSnapshot snapshot = WeatherSnapshot.of(false, false, 10, 10, 0, false);
        assertEquals(Forecast.noChange(CLEAR), ForecastCalculator.forecast(snapshot, DAY));
    }

    @Test
    void zeroCounterIsUnknown() {
        // After sleeping, both counters are 0: the game picks new random times on the next tick.
        assertEquals(Forecast.noChange(CLEAR), ForecastCalculator.forecast(clear(0, 0), DAY));
        // The end of the rain is unknown, but the thunder counter still turns the rain into a storm.
        WeatherSnapshot rain = WeatherSnapshot.of(true, false, 0, 500, 0, true);
        assertEquals(new Forecast(RAIN, STORM, 500), ForecastCalculator.forecast(rain, DAY));
    }

    @Test
    void forcedClearWeatherEndsInAThunderstorm() {
        // /weather clear 6000: both counters are held at 1, so rain and thunder start together right after.
        WeatherSnapshot snapshot = WeatherSnapshot.of(false, false, 1, 1, 6000, true);
        assertEquals(new Forecast(CLEAR, STORM, 6001), ForecastCalculator.forecast(snapshot, DAY));
        assertEquals(Forecast.noChange(CLEAR), ForecastCalculator.forecast(snapshot, 6000));
    }

    @Test
    void forcedClearWeatherStopsRainOnTheNextTick() {
        WeatherSnapshot snapshot = WeatherSnapshot.of(true, true, 0, 0, 6000, true);
        assertEquals(new Forecast(STORM, CLEAR, 1), ForecastCalculator.forecast(snapshot, DAY));
    }

    @Test
    void severalWeatherLevelsRunTheCountersFaster() {
        WeatherSnapshot snapshot = new WeatherSnapshot(false, false, 5001, 90000, 0, true, 2);
        assertEquals(new Forecast(CLEAR, RAIN, 2501), ForecastCalculator.forecast(snapshot, DAY));
    }

    /**
     * Compares the calculator with a literal step-by-step copy of the vanilla weather cycle on many
     * random states. Random re-rolls are replaced by "far in the future", which is what "unknown" means.
     */
    @Test
    void matchesStepByStepSimulation() {
        Random random = new Random(42);
        for (int i = 0; i < 20000; i++) {
            boolean raining = random.nextBoolean();
            boolean thundering = random.nextBoolean();
            int rainTime = random.nextInt(4) == 0 ? 0 : random.nextInt(3000);
            int thunderTime = random.nextInt(4) == 0 ? 0 : random.nextInt(3000);
            int clearTime = random.nextInt(3) == 0 ? random.nextInt(4) : 0;
            int perTick = 1 + random.nextInt(3);
            int horizon = 1 + random.nextInt(3000);
            WeatherSnapshot snapshot = new WeatherSnapshot(raining, thundering, rainTime, thunderTime, clearTime, true, perTick);
            assertEquals(simulate(snapshot, horizon), ForecastCalculator.forecast(snapshot, horizon), snapshot + " horizon " + horizon);
        }
    }

    private static Forecast simulate(WeatherSnapshot s, int horizon) {
        final int far = 1_000_000_000;
        boolean raining = s.raining(), thundering = s.thundering();
        int rainTime = s.rainTime(), thunderTime = s.thunderTime(), clear = s.clearWeatherTime();
        WeatherKind current = s.current();
        for (int tick = 1; tick <= horizon; tick++) {
            for (int step = 0; step < s.stepsPerTick(); step++) {
                if (clear > 0) {
                    clear--;
                    thunderTime = thundering ? 0 : 1;
                    rainTime = raining ? 0 : 1;
                    thundering = false;
                    raining = false;
                } else {
                    if (thunderTime > 0) {
                        if (--thunderTime == 0) {
                            thundering = !thundering;
                        }
                    } else {
                        thunderTime = far;
                    }
                    if (rainTime > 0) {
                        if (--rainTime == 0) {
                            raining = !raining;
                        }
                    } else {
                        rainTime = far;
                    }
                }
            }
            WeatherKind now = WeatherKind.of(raining, thundering);
            if (now != current) {
                return new Forecast(current, now, tick);
            }
        }
        return Forecast.noChange(current);
    }
}
