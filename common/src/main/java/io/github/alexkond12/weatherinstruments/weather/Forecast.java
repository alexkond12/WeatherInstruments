package io.github.alexkond12.weatherinstruments.weather;

/**
 * Result of {@link ForecastCalculator#forecast}.
 *
 * @param current    the weather now
 * @param target     the next different weather, or {@code current} if no change is known within the horizon
 * @param ticksUntil game ticks until {@code target} starts, or {@link #NO_CHANGE}
 */
public record Forecast(WeatherKind current, WeatherKind target, int ticksUntil) {
    public static final int NO_CHANGE = -1;

    public static Forecast noChange(WeatherKind current) {
        return new Forecast(current, current, NO_CHANGE);
    }

    public boolean hasChange() {
        return ticksUntil >= 0;
    }

    /** What a forecasting instrument shows: the coming weather, or the current one if nothing changes. */
    public WeatherKind shown() {
        return hasChange() ? target : current;
    }
}
