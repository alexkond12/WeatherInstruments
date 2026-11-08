package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.weather.WeatherSnapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BarometerLogicTest {
    @Test
    void forecastWithinHorizon() {
        BarometerLogic.Reading r = BarometerLogic.read(WeatherSnapshot.of(false, false, 1000, 90000, 0, true), 24000);
        assertEquals(WeatherKind.RAIN, r.shown());
        assertEquals(1000, r.ticksUntil());
        assertEquals(15, r.signal()); // 1 + floor(15 * (1 - 1000/24000)), the last fifteenth
        assertEquals(BarometerLogic.ANGLE_RAIN, BarometerLogic.needleAngle(r));
        assertTrue(BarometerLogic.trembles(r));
    }

    @Test
    void changeBeyondHorizonShowsCurrentWeather() {
        BarometerLogic.Reading r = BarometerLogic.read(WeatherSnapshot.of(false, false, 5000, 90000, 0, true), 2400);
        assertEquals(WeatherKind.CLEAR, r.shown());
        assertEquals(0, r.signal());
        assertEquals(BarometerLogic.ANGLE_CLEAR, BarometerLogic.needleAngle(r));
        assertFalse(BarometerLogic.trembles(r));
    }

    @Test
    void stormAhead() {
        BarometerLogic.Reading r = BarometerLogic.read(WeatherSnapshot.of(true, false, 9000, 3000, 0, true), 24000);
        assertEquals(WeatherKind.STORM, r.shown());
        assertEquals(BarometerLogic.ANGLE_STORM, BarometerLogic.needleAngle(r));
    }

    @Test
    void noWeather() {
        BarometerLogic.Reading r = BarometerLogic.read(null, 24000);
        assertTrue(r.noWeather());
        assertEquals(0, r.signal());
        assertEquals(BarometerLogic.ANGLE_RAIN, BarometerLogic.needleAngle(r));
    }

    @Test
    void updateTicksArePhaseShifted() {
        int updates = 0;
        for (long t = 0; t < 200; t++) {
            if (BarometerLogic.isUpdateTick(t, -12345, 20)) {
                updates++;
            }
        }
        assertEquals(10, updates);
        assertTrue(BarometerLogic.isUpdateTick(7, 0, 1));
    }
}
