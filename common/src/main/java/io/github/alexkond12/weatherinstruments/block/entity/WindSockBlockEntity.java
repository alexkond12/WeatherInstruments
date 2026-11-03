package io.github.alexkond12.weatherinstruments.block.entity;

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
 * Wind sock block entity (SPEC.md 5.7). The comparator shows the steady wind strength (without gusts)
 * in four steps. The sleeve is animated only from the smoothed strength, never from the gusts, which
 * is what made it smooth on the concept board.
 */
public class WindSockBlockEntity extends InstrumentBlockEntity {
    public static final int SEGMENTS = 4;

    private int signal;

    // Client only (SPEC.md 5.7).
    private boolean started;
    private long lastFrameNanos;
    private float direction;
    private float smoothStrength;
    private float phase;
    private float amplitude = 0.01F;
    private float droop = -0.33F;
    /** Per segment: rotation around Z and Y in radians, read by the renderer. */
    private final float[] rotZ = new float[SEGMENTS];
    private final float[] rotY = new float[SEGMENTS];

    public WindSockBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.WIND_SOCK.get(), pos, state);
    }

    @Override
    public int signal() {
        return signal;
    }

    @Override
    public void update(ServerLevel level) {
        float steady = Exposure.openToSky(level, worldPosition) ? WorldWind.steadyStrength(level, worldPosition, 0.0F) : 0.0F;
        int next = Signals.windSock(steady);
        if (next != signal) {
            signal = next;
            changedSignalOnly(level);
        }
    }

    /**
     * Client: advances the sleeve animation by the real time since the last frame and returns the
     * direction the sleeve points to (radians, wind direction + pi). {@link #segmentRotZ} and
     * {@link #segmentRotY} hold the segment angles afterwards.
     */
    public float animate(Level level, float partialTick, long nowNanos, boolean animate) {
        boolean open = Exposure.openToSky(level, worldPosition);
        float target = open ? WorldWind.steadyStrength(level, worldPosition, partialTick) : 0.0F;
        if (open || !started) {
            direction = WorldWind.at(level, worldPosition, partialTick).directionRad();
        }
        float dt = started ? Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F) : 0.0F;
        lastFrameNanos = nowNanos;
        if (!started || !animate) {
            started = true;
            // Final state without movement: stretched out according to the wind, no flapping.
            smoothStrength = target;
            amplitude = 0.0F;
            droop = -(1.0F - smoothStrength) * 0.42F;
        } else {
            smoothStrength += (target - smoothStrength) * Math.min(1.0F, dt * 0.8F);
            phase += dt * (2.2F + 3.5F * smoothStrength);            // the phase accumulates: no jumps
            amplitude += (0.05F * smoothStrength - amplitude) * Math.min(1.0F, dt * 1.5F);
            droop += (-(1.0F - smoothStrength) * 0.42F - droop) * Math.min(1.0F, dt * 1.2F);
        }
        for (int i = 0; i < SEGMENTS; i++) {
            rotZ[i] = droop + (float) Math.sin(phase - 0.8F * i) * amplitude;
            rotY[i] = (float) Math.sin(0.7F * phase - 0.9F * i) * amplitude * 0.8F;
        }
        return direction + (float) Math.PI;
    }

    public float segmentRotZ(int segment) {
        return rotZ[segment];
    }

    public float segmentRotY(int segment) {
        return rotY[segment];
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
