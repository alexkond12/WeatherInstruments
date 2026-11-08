package io.github.alexkond12.weatherinstruments.redstone;

import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignalsTest {
    private static final int H = 24000;

    @Test
    void barometer() {
        assertEquals(1, Signals.barometer(H, H));
        assertEquals(15, Signals.barometer(0, H));
        assertEquals(0, Signals.barometer(-1, H));
        assertEquals(8, Signals.barometer(H / 2, H));
        assertEquals(15, Signals.barometer(H / 15 - 1, H));    // the last fifteenth
        assertEquals(14, Signals.barometer(H / 15 + 1, H));
        int previous = 0;
        for (int t = H; t >= 0; t -= 100) {
            int signal = Signals.barometer(t, H);
            assertTrue(signal >= previous && signal >= 1 && signal <= 15, "t=" + t);
            previous = signal;
        }
    }

    @Test
    void vane() {
        assertEquals(4, Signals.vane(0.0F));                    // from the east
        assertEquals(0, Signals.vane((float) (Math.PI / 2)));   // from the north
        assertEquals(12, Signals.vane((float) Math.PI));         // from the west
        assertEquals(8, Signals.vane((float) (-Math.PI / 2)));  // from the south
        assertEquals(0, Signals.vane((float) (Math.PI / 2 + 4 * Math.PI)));
    }

    @Test
    void anemometer() {
        assertEquals(0, Signals.anemometer(0.0F));
        assertEquals(15, Signals.anemometer(1.0F));
        assertEquals(15, Signals.anemometer(1.7F));
        assertEquals(0, Signals.anemometer(-0.3F));
        assertEquals(9, Signals.anemometer(0.6F));
    }

    @Test
    void rainGauge() {
        assertEquals(0, Signals.rainGauge(-2));
        assertEquals(7, Signals.rainGauge(7));
        assertEquals(15, Signals.rainGauge(20));
    }

    @Test
    void thermometer() {
        assertEquals(0, Signals.thermometer(-1.0F));
        assertEquals(0, Signals.thermometer(0.0F));
        assertEquals(8, Signals.thermometer(0.5F));
        assertEquals(15, Signals.thermometer(1.0F));
        assertEquals(15, Signals.thermometer(3.0F));
    }

    @Test
    void stormGlass() {
        assertEquals(0, Signals.stormGlass(WeatherKind.CLEAR));
        assertEquals(8, Signals.stormGlass(WeatherKind.RAIN));
        assertEquals(15, Signals.stormGlass(WeatherKind.STORM));
    }

    @Test
    void windSock() {
        assertEquals(0, Signals.windSock(0.0F));
        assertEquals(0, Signals.windSock(0.15F));
        assertEquals(5, Signals.windSock(0.22F));
        assertEquals(10, Signals.windSock(0.6F));
        assertEquals(15, Signals.windSock(0.95F));
        for (float s = -0.5F; s <= 1.5F; s += 0.01F) {
            int v = Signals.windSock(s);
            assertTrue(v == 0 || v == 5 || v == 10 || v == 15, "s=" + s);
        }
    }
}
