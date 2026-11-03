package io.github.alexkond12.weatherinstruments.block;

import com.mojang.serialization.MapCodec;
import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Common base of every instrument: a block entity that the server updates every
 * {@code updateIntervalTicks} and that outputs a comparator signal (SPEC.md 3.3, 6).
 */
public abstract class InstrumentBlock extends BaseEntityBlock {
    /** Blocks are no longer serialized with codecs since 26.3; 26.1 and 26.2 still require one. */
    private final MapCodec<InstrumentBlock> codec = MapCodec.unit(this);

    protected InstrumentBlock(Properties properties) {
        super(properties);
    }

    // No @Override: the method only exists in Minecraft 26.1 and 26.2.
    public MapCodec<? extends InstrumentBlock> codec() {
        return codec;
    }

    /** The block entity type of this instrument. */
    protected abstract BlockEntityType<? extends InstrumentBlockEntity> blockEntityType();

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityType().create(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, blockEntityType(), InstrumentBlockEntity::serverTick);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof InstrumentBlockEntity instrument ? instrument.signal() : 0;
    }
}
