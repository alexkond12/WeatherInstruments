package io.github.alexkond12.weatherinstruments;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Basic sanity checks of the mod's constants. */
class WeatherInstrumentsTest {
    @Test
    void modIdMatchesGradleProperties() {
        assertEquals(System.getProperty("weatherinstruments.modId"), WeatherInstruments.MOD_ID);
    }

    @Test
    void modIdIsAValidNamespace() {
        // Minecraft namespaces may only contain these characters.
        assertTrue(WeatherInstruments.MOD_ID.matches("[a-z0-9_.-]+"), WeatherInstruments.MOD_ID);
    }
}
