package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Contents;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Falling;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.State;
import org.junit.jupiter.api.Test;

import static io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Timings.DEFAULT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RainGaugeLogicTest {
    private static State run(State state, Falling falling, boolean storm, boolean sun, boolean hot, int ticks) {
        // In steps of 20 ticks, like the block entity with the default update interval.
        for (int t = 0; t < ticks; t += 20) {
            state = RainGaugeLogic.step(state, falling, storm, sun, hot, 20, DEFAULT);
        }
        return state;
    }

    @Test
    void rainFillsOneLevelPer600Ticks() {
        assertEquals(1, run(State.EMPTY, Falling.RAIN, false, false, false, 600).level());
        assertEquals(0, run(State.EMPTY, Falling.RAIN, false, false, false, 580).level());
        assertEquals(15, run(State.EMPTY, Falling.RAIN, false, false, false, 20000).level());
    }

    @Test
    void stormFillsTwiceAsFast() {
        assertEquals(2, run(State.EMPTY, Falling.RAIN, true, false, false, 600).level());
    }

    @Test
    void snowMakesASnowGaugeAndFillsSlowly() {
        State snow = run(State.EMPTY, Falling.SNOW, false, false, false, 1200);
        assertEquals(new State(1, Contents.SNOW, 0), snow);
        // Water stays water when snow starts falling on it, but fills at the snow rate.
        State water = run(new State(3, Contents.WATER, 0), Falling.SNOW, false, false, false, 1200);
        assertEquals(4, water.level());
        assertEquals(Contents.WATER, water.contents());
    }

    @Test
    void evaporatesFasterInTheSun() {
        State full = new State(15, Contents.WATER, 0);
        assertEquals(14, run(full, Falling.NOTHING, false, true, false, 2400).level());
        assertEquals(15, run(full, Falling.NOTHING, false, false, false, 2400).level());
        assertEquals(14, run(full, Falling.NOTHING, false, false, false, 6000).level());
    }

    @Test
    void boilsAwayInHotDimensions() {
        assertEquals(State.EMPTY, run(new State(15, Contents.WATER, 0), Falling.NOTHING, false, false, true, 1500));
        // Rain cannot fill it there either.
        assertEquals(State.EMPTY, run(State.EMPTY, Falling.RAIN, false, false, true, 6000));
    }

    @Test
    void emptySnowGaugeTurnsBackIntoWater() {
        assertEquals(State.EMPTY, run(new State(1, Contents.SNOW, 0), Falling.NOTHING, false, true, false, 2400));
    }

    @Test
    void switchingBetweenFillingAndDryingDropsTheOtherProgress() {
        State half = run(State.EMPTY, Falling.RAIN, false, false, false, 400);
        assertEquals(400, half.progress());
        State drying = RainGaugeLogic.step(new State(5, Contents.WATER, 400), Falling.NOTHING, false, true, false, 20, DEFAULT);
        assertEquals(new State(5, Contents.WATER, -20), drying);
    }
}
