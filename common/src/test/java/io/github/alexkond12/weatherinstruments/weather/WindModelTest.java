package io.github.alexkond12.weatherinstruments.weather;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WindModelTest {
    private static final long OVERWORLD = WindModel.salt("minecraft:overworld");
    private static final WindModel.Strengths S = WindModel.Strengths.DEFAULT;

    @Test
    void sameInputsGiveTheSameWind() {
        for (int t = 0; t < 100000; t += 777) {
            assertEquals(WindModel.sample(t + 0.25, OVERWORLD, 0.3F, 0.1F, 80, 63, S),
                    WindModel.sample(t + 0.25, OVERWORLD, 0.3F, 0.1F, 80, 63, S));
        }
    }

    @Test
    void strengthStaysInRange() {
        for (int t = 0; t < 200000; t += 37) {
            for (int y : new int[]{-64, 0, 63, 120, 320}) {
                float s = WindModel.sample(t, OVERWORLD, 1.0F, 1.0F, y, 63, S).strength();
                assertTrue(s >= 0.0F && s <= 1.0F, "t=" + t + " y=" + y + " s=" + s);
                float calm = WindModel.sample(t, OVERWORLD, 0.0F, 0.0F, y, 63, S).strength();
                assertTrue(calm >= 0.0F && calm <= 1.0F);
            }
        }
    }

    @Test
    void differentSaltsGiveDifferentSeries() {
        long nether = WindModel.salt("minecraft:the_nether");
        assertNotEquals(OVERWORLD, nether);
        int differences = 0;
        for (int t = 0; t < 36000; t += 600) {
            if (WindModel.sample(t, OVERWORLD, 0, 0, 63, 63, S).directionRad()
                    != WindModel.sample(t, nether, 0, 0, 63, 63, S).directionRad()) {
                differences++;
            }
        }
        assertTrue(differences > 50);
    }

    @Test
    void stormsAreWindierThanClearWeather() {
        double clear = 0, storm = 0;
        for (int t = 0; t < 72000; t += 13) {
            clear += WindModel.sample(t, OVERWORLD, 0, 0, 63, 63, S).strength();
            storm += WindModel.sample(t, OVERWORLD, 1, 1, 63, 63, S).strength();
        }
        assertTrue(storm > clear * 2, "clear " + clear + ", storm " + storm);
    }

    @Test
    void steadyStrengthMatchesTheSpec() {
        // W·a with a = 0.6 at sea level
        assertEquals(0.22F * 0.6F, WindModel.steadyStrength(0, 0, 63, 63, S), 1e-6);
        assertEquals(0.95F * 1.4F > 1 ? 1.0F : 0.95F * 1.4F, WindModel.steadyStrength(1, 1, 300, 63, S), 1e-6);
    }

    @Test
    void bearing() {
        assertEquals(90.0F, Wind.bearingDegrees(0.0F), 1e-4);
        assertEquals(0.0F, Wind.bearingDegrees((float) (Math.PI / 2)), 1e-4);
        assertEquals(270.0F, Wind.bearingDegrees((float) Math.PI), 1e-4);
    }
}
