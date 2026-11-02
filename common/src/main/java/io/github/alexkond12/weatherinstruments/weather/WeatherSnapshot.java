package io.github.alexkond12.weatherinstruments.weather;

/**
 * The vanilla weather state of a server, read once by {@code world.WeatherReader}.
 *
 * @param raining          rain flag
 * @param thundering       thunder flag (only visible together with rain)
 * @param rainTime         steps until the rain flag flips; 0 means "not decided yet"
 * @param thunderTime      steps until the thunder flag flips; 0 means "not decided yet"
 * @param clearWeatherTime steps of forced clear weather left (set by {@code /weather clear})
 * @param cycleEnabled     whether the {@code minecraft:advance_weather} game rule is on
 * @param stepsPerTick     how many weather cycle steps happen per game tick. Since 26.1 the
 *                         counters are shared by the whole server and every level that can have
 *                         weather advances them once per tick, so with modded sky dimensions they
 *                         run faster. Vanilla: 1.
 */
public record WeatherSnapshot(boolean raining, boolean thundering, int rainTime, int thunderTime,
                              int clearWeatherTime, boolean cycleEnabled, int stepsPerTick) {
    public WeatherSnapshot {
        if (stepsPerTick < 1) {
            stepsPerTick = 1;
        }
    }

    /** Snapshot of a vanilla server with a single weather level. */
    public static WeatherSnapshot of(boolean raining, boolean thundering, int rainTime, int thunderTime,
                                     int clearWeatherTime, boolean cycleEnabled) {
        return new WeatherSnapshot(raining, thundering, rainTime, thunderTime, clearWeatherTime, cycleEnabled, 1);
    }

    /** The weather visible right now. */
    public WeatherKind current() {
        return WeatherKind.of(raining, thundering);
    }
}
