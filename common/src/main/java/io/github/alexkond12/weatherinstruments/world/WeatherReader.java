package io.github.alexkond12.weatherinstruments.world;

import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WeatherData;

/**
 * The only place that reads the game's weather counters.
 *
 * <p>Checked against the 26.1.2, 26.2 and 26.3 sources: the counters live in the server-wide
 * {@link WeatherData} ({@code MinecraftServer#getWeatherData}); {@code ServerLevel#advanceWeatherCycle}
 * advances them once per tick in every level that {@code canHaveWeather()}, if the
 * {@code minecraft:advance_weather} game rule ({@link GameRules#ADVANCE_WEATHER}) is on.</p>
 */
public final class WeatherReader {
    private WeatherReader() {
    }

    /** Whether the level has its own weather (sky light, no ceiling, not the End). */
    public static boolean hasWeather(ServerLevel level) {
        return level.canHaveWeather();
    }

    public static WeatherSnapshot read(ServerLevel level) {
        MinecraftServer server = level.getServer();
        WeatherData data = server.getWeatherData();
        return new WeatherSnapshot(data.isRaining(), data.isThundering(), data.getRainTime(), data.getThunderTime(),
                data.getClearWeatherTime(), level.getGameRules().get(GameRules.ADVANCE_WEATHER), weatherLevels(server));
    }

    /** Number of levels that advance the shared counters each tick (1 in vanilla: the overworld). */
    private static int weatherLevels(MinecraftServer server) {
        int count = 0;
        for (ServerLevel level : server.getAllLevels()) {
            if (level.canHaveWeather()) {
                count++;
            }
        }
        return Math.max(1, count);
    }
}
