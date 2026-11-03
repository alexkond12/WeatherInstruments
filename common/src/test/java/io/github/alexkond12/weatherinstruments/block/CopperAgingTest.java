package io.github.alexkond12.weatherinstruments.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
