package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.world.Exposure;
import io.github.alexkond12.weatherinstruments.world.WorldWind;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Anemometer block entity (SPEC.md 5.4). The comparator shows the instant wind strength with gusts
 * (0 when sheltered). Clients compute the wind themselves, so the signal is not synced.
 */
public class AnemometerBlockEntity extends InstrumentBlockEntity {
    /** How fast the cups slow down when the wind drops (SPEC.md 5.4), rad/s². */
    private static final float DECELERATION = 1.5F;
    private static final float TWO_PI = (float) (Math.PI * 2);

    private int signal;

    // Client only: the rotor angle is accumulated, so speed changes never make it jump.
    private float rotorAngle;
    private float angularSpeed;
    private long lastFrameNanos;

    public AnemometerBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.ANEMOMETER.get(), pos, state);
    }

    @Override
    public int signal() {
        return signal;
    }

    @Override
    public void update(ServerLevel level) {
        float strength = Exposure.openToSky(level, worldPosition) ? WorldWind.at(level, worldPosition, 0.0F).strength() : 0.0F;
        int next = Signals.anemometer(strength);
        if (next != signal) {
            signal = next;
            changedSignalOnly(level);
        }
    }

    /**
     * Client: rotor angle in radians. Spins at {@code 0.6 + 11·s} rad/s with the instant wind strength
     * {@code s}, slower the more its copper has aged ({@link CopperAging#anemometerSpeed}); sheltered
     * it slows down at 1.5 rad/s² until it stops.
     */
    public float animateRotor(Level level, float partialTick, long nowNanos, boolean animate) {
        if (lastFrameNanos == 0 || !animate) {
            lastFrameNanos = nowNanos;
            return rotorAngle;
        }
        float dt = Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F);
        lastFrameNanos = nowNanos;
        float target = Exposure.openToSky(level, worldPosition)
                ? (0.6F + 11.0F * WorldWind.at(level, worldPosition, partialTick).strength()) * CopperAging.anemometerSpeed(stage()) : 0.0F;
        angularSpeed = target >= angularSpeed ? target : Math.max(target, angularSpeed - DECELERATION * dt);
        rotorAngle = (rotorAngle + angularSpeed * dt) % TWO_PI;
        return rotorAngle;
    }

    /** Copper stage of the instrument (0 = fresh .. 3 = oxidized). */
    private int stage() {
        return getBlockState().getBlock() instanceof InstrumentBlock instrument ? instrument.copperStage() : 0;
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
