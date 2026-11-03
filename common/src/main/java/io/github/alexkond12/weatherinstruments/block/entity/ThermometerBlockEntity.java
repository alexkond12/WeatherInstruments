package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.world.WorldTemperature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Thermometer block entity (SPEC.md 5.6). The temperature comes from the biome and the weather, which
 * both sides know, so only the comparator signal is kept on the server; the client computes the
 * column height itself.
 */
public class ThermometerBlockEntity extends InstrumentBlockEntity {
    /** Client: recompute the temperature at most once per second. */
    private static final int CLIENT_REFRESH_TICKS = 20;

    private int signal;

    // Client only.
    private float targetTemperature = Float.NaN;
    private long targetComputedAt = Long.MIN_VALUE;
    private float shownTemperature = Float.NaN;
    private long lastFrameNanos;

    public ThermometerBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.THERMOMETER.get(), pos, state);
    }

    @Override
    public int signal() {
        return signal;
    }

    @Override
    public void update(ServerLevel level) {
        int next = Signals.thermometer(WorldTemperature.at(level, worldPosition));
        if (next != signal) {
            signal = next;
            changed(level, true);
        }
    }

    /**
     * Client: the column height 0..1, easing towards the temperature at 0.5 per second of real time
     * (SPEC.md 5.6); {@code animate = false} jumps straight to it.
     */
    public float animateColumn(Level level, long nowNanos, boolean animate) {
        long time = level.getGameTime();
        if (Float.isNaN(targetTemperature) || time - targetComputedAt >= CLIENT_REFRESH_TICKS || time < targetComputedAt) {
            targetTemperature = WorldTemperature.at(level, worldPosition);
            targetComputedAt = time;
        }
        if (!animate || Float.isNaN(shownTemperature)) {
            shownTemperature = targetTemperature;
        } else {
            float dt = Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F);
            float step = 0.5F * dt;
            float delta = targetTemperature - shownTemperature;
            shownTemperature += Math.max(-step, Math.min(step, delta));
        }
        lastFrameNanos = nowNanos;
        return shownTemperature;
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
