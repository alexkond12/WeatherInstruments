package io.github.alexkond12.weatherinstruments.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CopperAgingTest {
    @Test
    void nextAndPreviousStage() {
        assertEquals(1, CopperAging.next(0));
        assertEquals(3, CopperAging.next(2));
        assertEquals(-1, CopperAging.next(3));
        assertEquals(-1, CopperAging.previous(0));
        assertEquals(0, CopperAging.previous(1));
        assertEquals(2, CopperAging.previous(3));
    }

    @Test
    void agingAndScrapingAreInverse() {
        for (int stage = 0; stage < CopperAging.OXIDIZED; stage++) {
            assertEquals(stage, CopperAging.previous(CopperAging.next(stage)));
        }
    }

    @Test
    void waxPairsShareTheStage() {
        assertEquals("barometer", CopperAging.barometerId(0, false));
        assertEquals("waxed_barometer", CopperAging.barometerId(0, true));
        assertEquals("exposed_barometer", CopperAging.barometerId(1, false));
        assertEquals("waxed_exposed_barometer", CopperAging.barometerId(1, true));
        assertEquals("waxed_oxidized_barometer", CopperAging.barometerId(3, true));
        for (int stage = 0; stage < CopperAging.STAGES; stage++) {
            assertEquals("waxed_" + CopperAging.barometerId(stage, false), CopperAging.barometerId(stage, true));
        }
    }

    @Test
    void stageNamesMatchVanilla() {
        assertEquals("unaffected", CopperAging.stageName(0));
        assertEquals("oxidized", CopperAging.stageName(3));
    }

    @Test
    void idsOfOtherInstruments() {
        assertEquals("rain_gauge", CopperAging.id("rain_gauge", 0, false));
        assertEquals("weathered_storm_glass", CopperAging.id("storm_glass", 2, false));
        assertEquals("waxed_exposed_weather_vane", CopperAging.id("weather_vane", 1, true));
    }

    @Test
    void patinaSlowsTheAnemometerAndTheVane() {
        assertEquals(1.0F, CopperAging.anemometerSpeed(0));
        assertEquals(1.0F, CopperAging.vaneTurnSpeed(0));
        for (int stage = 1; stage < CopperAging.STAGES; stage++) {
            assertTrue(CopperAging.anemometerSpeed(stage) < CopperAging.anemometerSpeed(stage - 1), "anemometer, stage " + stage);
            assertTrue(CopperAging.vaneTurnSpeed(stage) < CopperAging.vaneTurnSpeed(stage - 1), "vane, stage " + stage);
            assertTrue(CopperAging.vaneTurnSpeed(stage) > 0.0F, "the vane still turns, stage " + stage);
        }
        // Out-of-range stages are clamped instead of failing.
        assertEquals(CopperAging.anemometerSpeed(3), CopperAging.anemometerSpeed(7));
    }
}
