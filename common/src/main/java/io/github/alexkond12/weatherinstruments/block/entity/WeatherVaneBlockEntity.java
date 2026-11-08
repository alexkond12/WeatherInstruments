package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.weather.Wind;
import io.github.alexkond12.weatherinstruments.world.Exposure;
import io.github.alexkond12.weatherinstruments.world.WorldWind;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Weather vane block entity (SPEC.md 5.3). The wind is deterministic, so both sides compute it; the
 * server only keeps the comparator signal (the compass point), which stays put while sheltered.
 */
public class WeatherVaneBlockEntity extends InstrumentBlockEntity {
    private static final float TWO_PI = (float) (Math.PI * 2);

    /** Fastest turn of a fresh vane, radians per second. */
    private static final float MAX_TURN_RATE = 3.0F;

    private int signal;

    // Client only: the arrow angle eases towards the wind along the shortest way round.
    private float arrowAngle = Float.NaN;
    private long lastFrameNanos;

    public WeatherVaneBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.WEATHER_VANE.get(), pos, state);
    }

    @Override
    public int signal() {
        return signal;
    }

    @Override
    public void update(ServerLevel level) {
        if (!Exposure.openToSky(level, worldPosition)) {
            return; // sheltered: keeps the last direction
        }
        int next = Signals.vane(WorldWind.at(level, worldPosition, 0.0F).directionRad());
        if (next != signal) {
            signal = next;
            changed(level, true);
        }
    }

    /**
     * Client: the arrow angle in radians (0 = pointing east, counter-clockwise from above). Eases at
     * 1.5/s along the shortest way and sways a little; sheltered it stays where it is.
     */
    public float animateArrow(Level level, float partialTick, long nowNanos, boolean animate) {
        boolean open = Exposure.openToSky(level, worldPosition);
        Wind wind = WorldWind.at(level, worldPosition, partialTick);
        float target = wind.directionRad();
        if (Float.isNaN(arrowAngle)) {
            arrowAngle = target;
        } else if (open) {
            if (!animate) {
                arrowAngle = target;
            } else {
                float dt = Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F);
                // Eases at 1.5/s and turns at most 3 rad/s for fresh copper; aged copper is slower in
                // both, so an oxidized vane takes many seconds to follow a change of wind.
                float speed = CopperAging.vaneTurnSpeed(stage());
                float step = wrap(target - arrowAngle) * Math.min(1.0F, dt * 1.5F * speed);
                float maxStep = MAX_TURN_RATE * speed * dt;
                arrowAngle += Math.max(-maxStep, Math.min(maxStep, step));
                arrowAngle = wrap(arrowAngle);
            }
        }
        lastFrameNanos = nowNanos;
        if (!open || !animate) {
            return arrowAngle;
        }
        double seconds = nowNanos / 1.0e9;
        boolean storm = level.getThunderLevel(partialTick) > 0.5F;
        // Half of SPEC.md 5.3 (0.08 / 0.02 rad): the author found the swaying too strong.
        float sway = storm ? 0.04F * (float) Math.sin(seconds * 1.1 * TWO_PI) : 0.01F * (float) Math.sin(seconds * 0.3 * TWO_PI);
        // A stiff old bearing sways less too.
        return arrowAngle + sway * (0.3F + 0.7F * CopperAging.vaneTurnSpeed(stage()));
    }

    /** Copper stage of the instrument (0 = fresh .. 3 = oxidized). */
    private int stage() {
        return getBlockState().getBlock() instanceof InstrumentBlock instrument ? instrument.copperStage() : 0;
    }

    /** Angle difference in (-pi, pi]. */
    private static float wrap(float angle) {
        float a = angle % TWO_PI;
        if (a > Math.PI) {
            a -= TWO_PI;
        } else if (a <= -Math.PI) {
            a += TWO_PI;
        }
        return a;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("signal", signal);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        signal = Math.max(0, Math.min(15, input.getIntOr("signal", 0)));
    }
}
