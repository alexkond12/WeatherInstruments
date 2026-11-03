package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.BarometerLogic;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Common base of the instrument block entities (SPEC.md 3.2, 3.3). The server calls {@link #update}
 * every {@code updateIntervalTicks}, phase-shifted by position; the vanilla block entity data is
 * synced to clients (no custom packets).
 */
public abstract class InstrumentBlockEntity extends BlockEntity {
    protected InstrumentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Current comparator output 0..15. */
    public abstract int signal();

    /** Recomputes the instrument on the server; public for game tests. */
    public abstract void update(ServerLevel level);

    public static void serverTick(Level level, BlockPos pos, BlockState state, InstrumentBlockEntity instrument) {
        int interval = WIConfig.get().updateIntervalTicks;
        if (level instanceof ServerLevel serverLevel && BarometerLogic.isUpdateTick(level.getGameTime(), pos.hashCode(), interval)) {
            instrument.update(serverLevel);
        }
    }

    /** Saves, syncs to clients and, if the signal changed, updates comparators. */
    protected void changed(ServerLevel level, boolean signalChanged) {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        if (signalChanged) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    /**
     * Saves and updates comparators without syncing to clients: for instruments whose clients compute
     * everything they show themselves and whose signal changes often (wind).
     */
    protected void changedSignalOnly(ServerLevel level) {
        setChanged();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
