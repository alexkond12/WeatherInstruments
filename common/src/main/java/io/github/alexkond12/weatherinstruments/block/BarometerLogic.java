package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.weather.Forecast;
import io.github.alexkond12.weatherinstruments.weather.ForecastCalculator;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;

/** What a barometer shows and outputs (SPEC.md 5.1). Pure logic, unit-tested. */
public final class BarometerLogic {
    /** Needle angles in degrees, seen from the front, counter-clockwise positive. */
    public static final float ANGLE_CLEAR = 55.0F;
    public static final float ANGLE_RAIN = 0.0F;
    public static final float ANGLE_STORM = -55.0F;

    /**
     * Everything the block entity stores and syncs.
     *
     * @param noWeather the dimension has no weather: needle on "rain", signal 0
     */
    public record Reading(boolean noWeather, WeatherKind current, WeatherKind target, int ticksUntil, int signal) {
        public static final Reading NO_WEATHER = new Reading(true, WeatherKind.RAIN, WeatherKind.RAIN, Forecast.NO_CHANGE, 0);

        /** The weather the needle points at. */
        public WeatherKind shown() {
            return ticksUntil >= 0 ? target : current;
        }
    }

    private BarometerLogic() {
    }

    /**
     * @param snapshot the weather, or {@code null} in a dimension without weather
     * @param horizon  forecast horizon of the copper stage, in ticks
     */
    public static Reading read(WeatherSnapshot snapshot, int horizon) {
        if (snapshot == null) {
            return Reading.NO_WEATHER;
        }
        Forecast forecast = ForecastCalculator.forecast(snapshot, horizon);
        return new Reading(false, forecast.current(), forecast.target(), forecast.ticksUntil(),
                Signals.barometer(forecast.ticksUntil(), horizon));
    }

    /** Target needle angle in degrees. */
    public static float needleAngle(Reading reading) {
        if (reading.noWeather()) {
            return ANGLE_RAIN;
        }
        return switch (reading.shown()) {
            case CLEAR -> ANGLE_CLEAR;
            case RAIN -> ANGLE_RAIN;
            case STORM -> ANGLE_STORM;
        };
    }

    /** The needle trembles when the change is very close (SPEC.md 5.1). */
    public static boolean trembles(Reading reading) {
        return reading.signal() >= 13;
    }

    /**
     * Whether the block entity runs its update this tick: every {@code interval} ticks, phase-shifted
     * by position so that instruments do not all update on the same tick (SPEC.md 3.3).
     */
    public static boolean isUpdateTick(long gameTime, int positionHash, int interval) {
        return Math.floorMod(gameTime + positionHash, (long) Math.max(1, interval)) == 0;
    }
}
