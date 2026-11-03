package io.github.alexkond12.weatherinstruments.block;

/**
 * How the rain gauge fills and dries up (SPEC.md 5.5). Pure logic, unit-tested; the block entity
 * feeds it what falls on the gauge and the config timings.
 */
public final class RainGaugeLogic {
    public static final int MAX_LEVEL = 15;

    public enum Contents {
        WATER("water"), SNOW("snow");

        private final String id;

        Contents(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public static Contents byId(String id) {
            return SNOW.id.equals(id) ? SNOW : WATER;
        }
    }

    /** What falls on the gauge right now. */
    public enum Falling { NOTHING, RAIN, SNOW }

    /**
     * @param level    0..15
     * @param contents water or snow
     * @param progress ticks collected towards the next level change; positive while filling,
     *                 negative while drying up
     */
    public record State(int level, Contents contents, int progress) {
        public static final State EMPTY = new State(0, Contents.WATER, 0);
    }

    /** Ticks per level step from the config ({@code rainGauge.*}). */
    public record Timings(int fillRain, int fillStorm, int fillSnow, int evaporateDay, int evaporateNight, int evaporateHot) {
        public static final Timings DEFAULT = new Timings(600, 300, 1200, 2400, 6000, 100);
    }

    private RainGaugeLogic() {
    }

    /**
     * Advances the gauge by {@code ticks}.
     *
     * @param falling     rain or snow falling on the gauge (already 0 when sheltered)
     * @param storm       a thunderstorm (faster rain)
     * @param sunAndSky   daytime and open to the sky (faster evaporation)
     * @param waterBoils  a dimension where water evaporates at once, like the Nether
     */
    public static State step(State state, Falling falling, boolean storm, boolean sunAndSky, boolean waterBoils,
                             int ticks, Timings timings) {
        int level = state.level();
        Contents contents = state.contents();
        if (falling != Falling.NOTHING && !waterBoils) {
            // Snow into an empty gauge makes it a snow gauge; water stays water but fills at the snow rate.
            if (falling == Falling.SNOW && level == 0) {
                contents = Contents.SNOW;
            }
            int rate = falling == Falling.SNOW ? timings.fillSnow() : storm ? timings.fillStorm() : timings.fillRain();
            int progress = Math.max(0, state.progress()) + ticks;
            while (progress >= rate && level < MAX_LEVEL) {
                progress -= rate;
                level++;
            }
            return new State(level, contents, level >= MAX_LEVEL ? 0 : progress);
        }
        if (level == 0) {
            return State.EMPTY;
        }
        // Dry up (snow melts at the same pace).
        int rate = waterBoils ? timings.evaporateHot() : sunAndSky ? timings.evaporateDay() : timings.evaporateNight();
        int progress = Math.min(0, state.progress()) - ticks;
        while (-progress >= rate && level > 0) {
            progress += rate;
            level--;
        }
        return level == 0 ? State.EMPTY : new State(level, contents, progress);
    }
}
