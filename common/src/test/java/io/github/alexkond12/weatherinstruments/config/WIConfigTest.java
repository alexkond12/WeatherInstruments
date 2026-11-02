package io.github.alexkond12.weatherinstruments.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WIConfigTest {
    @TempDir
    Path dir;

    @Test
    void createsTheFileWithDefaults() throws IOException {
        WIConfig.load(dir);
        Path file = dir.resolve(WIConfig.FILE_NAME);
        assertTrue(Files.isRegularFile(file));
        JsonObject json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(20, json.get("updateIntervalTicks").getAsInt());
        assertEquals(600, json.getAsJsonObject("rainGauge").get("fillTicksRain").getAsInt());
        assertArrayEquals(new int[]{24000, 14400, 7200, 2400}, WIConfig.get().barometer.horizonTicks);
    }

    @Test
    void clampsInvalidValuesAndFillsMissingOnes() throws IOException {
        Files.writeString(dir.resolve(WIConfig.FILE_NAME), """
                {
                  "updateIntervalTicks": 0,
                  "barometer": { "horizonTicks": [100, 14400, 7200, 999999] },
                  "wind": { "storm": 3.5 },
                  "rainGauge": { "fillTicksRain": 1 }
                }
                """, StandardCharsets.UTF_8);
        WIConfig.load(dir);
        WIConfig c = WIConfig.get();
        assertEquals(1, c.updateIntervalTicks);
        assertArrayEquals(new int[]{200, 14400, 7200, 72000}, c.barometer.horizonTicks);
        assertEquals(1.0F, c.wind.storm);
        assertEquals(0.22F, c.wind.clear);           // missing key keeps its default
        assertEquals(20, c.rainGauge.fillTicksRain);
        assertEquals(12000, c.stormGlass.horizonTicks); // missing section keeps its defaults
    }

    @Test
    void wrongHorizonCountFallsBackToDefaults() throws IOException {
        Files.writeString(dir.resolve(WIConfig.FILE_NAME), "{ \"barometer\": { \"horizonTicks\": [1000] } }", StandardCharsets.UTF_8);
        WIConfig.load(dir);
        assertArrayEquals(new int[]{24000, 14400, 7200, 2400}, WIConfig.get().barometer.horizonTicks);
    }

    @Test
    void brokenJsonUsesDefaults() throws IOException {
        Files.writeString(dir.resolve(WIConfig.FILE_NAME), "{ not json", StandardCharsets.UTF_8);
        WIConfig.load(dir);
        assertEquals(20, WIConfig.get().updateIntervalTicks);
    }

    @Test
    void testOverridesAreRestored() {
        WIConfig.load(dir);
        try (var ignored = WIConfig.overrideForTests(c -> {
            c.rainGauge.fillTicksRain = 1;
            c.updateIntervalTicks = 1;
        })) {
            assertEquals(1, WIConfig.get().rainGauge.fillTicksRain); // below the file minimum is allowed in tests
            assertEquals(1, WIConfig.get().updateIntervalTicks);
        }
        assertEquals(600, WIConfig.get().rainGauge.fillTicksRain);
        assertEquals(20, WIConfig.get().updateIntervalTicks);
    }

    @Test
    void clientConfig() throws IOException {
        Files.writeString(dir.resolve(WIClientConfig.FILE_NAME), "{ \"animationDistance\": 500 }", StandardCharsets.UTF_8);
        WIClientConfig.load(dir);
        assertEquals(128, WIClientConfig.get().animationDistance);
        assertTrue(WIClientConfig.get().animations);
    }
}
