package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.BarometerBlock;
import io.github.alexkond12.weatherinstruments.block.BarometerLogic;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Barometer block entity (SPEC.md 5.1). The server recomputes the forecast every
 * {@code updateIntervalTicks}; when what the barometer shows or outputs changes, the data is saved,
 * sent to clients (vanilla block entity sync, no custom packets) and comparators are updated.
 *
 * <p>NBT keys (stable, settable with {@code /data}): {@code target}, {@code current}, {@code ticksUntil},
 * {@code signal}, {@code noWeather}, {@code updatedAt}.</p>
 */
public class BarometerBlockEntity extends BlockEntity {
    private BarometerLogic.Reading reading = new BarometerLogic.Reading(false, WeatherKind.CLEAR, WeatherKind.CLEAR, -1, 0);
    /** Game time of the last change; lets clients count {@code ticksUntil} down between syncs. */
    private long updatedAt;

    // Client only: the needle eases towards its target (SPEC.md 5.1).
    private float needleAngle = Float.NaN;
    private long lastFrameNanos;

    public BarometerBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.BAROMETER.get(), pos, state);
    }

    public BarometerLogic.Reading reading() {
        return reading;
    }

    /** Ticks until the forecast change as of {@code gameTime}, or -1 (also works on the client). */
    public int ticksUntil(long gameTime) {
        return reading.ticksUntil() < 0 ? -1 : (int) Math.max(0, reading.ticksUntil() - (gameTime - updatedAt));
    }

    public int stage() {
        return getBlockState().getBlock() instanceof BarometerBlock barometer ? barometer.stage() : 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BarometerBlockEntity barometer) {
        int interval = WIConfig.get().updateIntervalTicks;
        if (level instanceof ServerLevel serverLevel && BarometerLogic.isUpdateTick(level.getGameTime(), pos.hashCode(), interval)) {
            barometer.update(serverLevel);
        }
    }

    /** Recomputes the reading now; public for game tests. */
    public void update(ServerLevel level) {
        int horizon = WIConfig.get().barometerHorizon(stage());
        BarometerLogic.Reading next = BarometerLogic.read(
                WeatherReader.hasWeather(level) ? WeatherReader.read(level) : null, horizon);
        BarometerLogic.Reading previous = reading;
        boolean visibleChange = next.noWeather() != previous.noWeather() || next.current() != previous.current()
                || next.target() != previous.target() || next.signal() != previous.signal();
        reading = next;
        if (visibleChange) {
            updatedAt = level.getGameTime();
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            if (next.signal() != previous.signal()) {
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    }

    // ---- Client animation state ---------------------------------------------------------------

    /**
     * Eases the needle towards {@code targetDegrees} exponentially at 2.2/s of real time and returns
     * the current angle. Called by the renderer once per frame.
     */
    public float animateNeedle(float targetDegrees, long nowNanos, boolean animate) {
        if (!animate || Float.isNaN(needleAngle)) {
            needleAngle = targetDegrees;
        } else {
            float dt = Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F);
            needleAngle += (targetDegrees - needleAngle) * Math.min(1.0F, dt * 2.2F);
        }
        lastFrameNanos = nowNanos;
        return needleAngle;
    }

    // ---- Saving and syncing -------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("current", reading.current().id());
        output.putString("target", reading.target().id());
        output.putInt("ticksUntil", reading.ticksUntil());
        output.putInt("signal", reading.signal());
        output.putBoolean("noWeather", reading.noWeather());
        output.putLong("updatedAt", updatedAt);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        reading = new BarometerLogic.Reading(
                input.getBooleanOr("noWeather", false),
                WeatherKind.byId(input.getStringOr("current", "clear")),
                WeatherKind.byId(input.getStringOr("target", "clear")),
                input.getIntOr("ticksUntil", -1),
                Math.max(0, Math.min(15, input.getIntOr("signal", 0))));
        updatedAt = input.getLongOr("updatedAt", 0L);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /** Data carried over when the block changes stage or wax (see BarometerBlock#replace). */
    public record Saved(BarometerLogic.Reading reading, long updatedAt) {
    }

    public Saved save() {
        return new Saved(reading, updatedAt);
    }

    public void restore(Saved saved) {
        reading = saved.reading();
        updatedAt = saved.updatedAt();
        setChanged();
    }
}
