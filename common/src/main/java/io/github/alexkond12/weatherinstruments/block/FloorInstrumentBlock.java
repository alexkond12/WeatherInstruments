package io.github.alexkond12.weatherinstruments.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * An instrument that stands on the floor like a lantern (SPEC.md 5.0): needs support in the centre
 * of the top face of the block below and breaks without it.
 */
public abstract class FloorInstrumentBlock extends InstrumentBlock {
    private final VoxelShape outline;
    private final VoxelShape collision;

    /**
     * @param outline   selection box in pixels {x0, y0, z0, x1, y1, z1}
     * @param collision collision box in pixels (usually just the base and the pole)
     * @param copper    copper stage and wax, or {@code null} (the wind sock)
     */
    protected FloorInstrumentBlock(Properties properties, double[] outline, double[] collision, @Nullable Copper copper) {
        super(properties, copper);
        this.outline = Block.box(outline[0], outline[1], outline[2], outline[3], outline[4], outline[5]);
        this.collision = Block.box(collision[0], collision[1], collision[2], collision[3], collision[4], collision[5]);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return outline;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return collision;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState,
                                     RandomSource random) {
        return directionToNeighbour == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }
}
