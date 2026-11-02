package io.github.alexkond12.weatherinstruments.weather;

/**
 * Predicts the next weather change from the vanilla weather counters.
 *
 * <p>Mirrors {@code ServerLevel#advanceWeatherCycle} (identical in 26.1.2, 26.2 and 26.3), one call
 * of which is a <em>step</em>:</p>
 * <pre>
 * if clearWeatherTime &gt; 0:
 *     clearWeatherTime--; thunderTime = thundering ? 0 : 1; rainTime = raining ? 0 : 1
 *     thundering = raining = false
 * else:
 *     if thunderTime &gt; 0: if --thunderTime == 0: thundering = !thundering
 *     else: thunderTime = random (duration or delay)
 *     the same for rainTime and raining
 * </pre>
 * <p>Only the next flip of each counter is known; what follows is decided by the game later.
 * Note the vanilla quirk this implies: while forced clear weather lasts both counters are held at 1,
 * so the step after it ends turns rain <em>and</em> thunder on, i.e. a thunderstorm starts.</p>
 */
public final class ForecastCalculator {
    private ForecastCalculator() {
    }

    /**
     * @param snapshot     the current weather state
     * @param horizonTicks how far ahead to look, in game ticks
     * @return the first visible weather change within the horizon, or "no change"
     */
    public static Forecast forecast(WeatherSnapshot snapshot, int horizonTicks) {
        WeatherKind current = snapshot.current();
        if (!snapshot.cycleEnabled()) {
            return Forecast.noChange(current);
        }

        // Known future steps at which something happens; Integer.MAX_VALUE = unknown.
        int forceClearStep = Integer.MAX_VALUE;
        int rainStep;
        int thunderStep;
        int clear = snapshot.clearWeatherTime();
        if (clear > 0) {
            forceClearStep = 1;
            // The last forced-clear step sets each counter to 0 if its flag was still on before that
            // step (only possible when one step is left), otherwise to 1.
            int rainTime = clear == 1 && snapshot.raining() ? 0 : 1;
            int thunderTime = clear == 1 && snapshot.thundering() ? 0 : 1;
            rainStep = rainTime > 0 ? clear + rainTime : Integer.MAX_VALUE;
            thunderStep = thunderTime > 0 ? clear + thunderTime : Integer.MAX_VALUE;
        } else {
            rainStep = snapshot.rainTime() > 0 ? snapshot.rainTime() : Integer.MAX_VALUE;
            thunderStep = snapshot.thunderTime() > 0 ? snapshot.thunderTime() : Integer.MAX_VALUE;
        }

        // Apply the events tick by tick: only the state at the end of a tick is visible.
        boolean raining = snapshot.raining();
        boolean thundering = snapshot.thundering();
        while (true) {
            int nextStep = Math.min(forceClearStep, Math.min(rainStep, thunderStep));
            if (nextStep == Integer.MAX_VALUE) {
                return Forecast.noChange(current);
            }
            int tick = toTicks(nextStep, snapshot);
            if (tick > horizonTicks) {
                return Forecast.noChange(current);
            }
            int lastStepOfTick = (int) Math.min(Integer.MAX_VALUE - 1L, (long) tick * snapshot.stepsPerTick());
            if (forceClearStep <= lastStepOfTick) {
                raining = false;
                thundering = false;
                forceClearStep = Integer.MAX_VALUE;
            }
            if (rainStep <= lastStepOfTick) {
                raining = !raining;
                rainStep = Integer.MAX_VALUE;
            }
            if (thunderStep <= lastStepOfTick) {
                thundering = !thundering;
                thunderStep = Integer.MAX_VALUE;
            }
            WeatherKind next = WeatherKind.of(raining, thundering);
            if (next != current) {
                return new Forecast(current, next, tick);
            }
        }
    }

    /** Game ticks until the given step has happened. */
    private static int toTicks(int step, WeatherSnapshot snapshot) {
        int perTick = snapshot.stepsPerTick();
        return (int) ((step + (long) perTick - 1) / perTick);
    }
}
