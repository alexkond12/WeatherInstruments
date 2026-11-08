package io.github.alexkond12.weatherinstruments.redstone;

import io.github.alexkond12.weatherinstruments.weather.Forecast;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.weather.Wind;

/** Comparator output of every instrument, 0..15 (SPEC.md section 6). */
public final class Signals {
    public static final int MAX = 15;

    private Signals() {
    }

    /**
     * Rises from 1 to 15 as the forecast change approaches, 0 when no change is expected.
     *
     * @param ticksUntil {@link Forecast#ticksUntil()}, negative for "no change"
     * @param horizon    forecast horizon of the barometer's copper stage, in ticks
     */
    public static int barometer(int ticksUntil, int horizon) {
        if (ticksUntil < 0 || horizon <= 0) {
            return 0;
        }
        // 15 levels of horizon/15 each: 1 at the far end, 15 in the last fifteenth (0 is "no change").
        return clamp(1 + (int) Math.floor(15.0 * (1.0 - (double) ticksUntil / horizon)));
    }

    /** Which weather is coming: clear 0, rain 8, thunderstorm 15. */
    public static int stormGlass(WeatherKind shown) {
        return switch (shown) {
            case CLEAR -> 0;
            case RAIN -> 8;
            case STORM -> 15;
        };
    }

    /** Compass point the wind comes from: 0 = N, 4 = E, 8 = S, 12 = W. */
    public static int vane(float directionRad) {
        return Math.round(Wind.bearingDegrees(directionRad) / 22.5F) % 16;
    }

    /** Wind strength with gusts. */
    public static int anemometer(float strength) {
        return clamp(Math.round(MAX * strength));
    }

    /** Fill level of the rain gauge. */
    public static int rainGauge(int level) {
        return clamp(level);
    }

    /** Normalized temperature 0..1. */
    public static int thermometer(float t) {
        return clamp(Math.round(MAX * t));
    }

    /** Rough wind indicator from the steady wind strength: 0, 5, 10 or 15. */
    public static int windSock(float steadyStrength) {
        return clamp(Math.round(Math.max(0.0F, steadyStrength) * 3.0F) * 5);
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(v, MAX);
    }
}
