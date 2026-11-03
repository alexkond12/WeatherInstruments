package io.github.alexkond12.weatherinstruments.block;

import com.mojang.serialization.MapCodec;
import io.github.alexkond12.weatherinstruments.block.entity.BarometerBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Barometer (SPEC.md 5.1): hangs on a wall like a wall torch, shows the coming weather with a needle
 * and outputs it to comparators. There are 8 blocks: 4 copper stages, each plain and waxed. The plain
 * ones age ({@link WeatheringBarometerBlock}); honeycomb waxes, an axe removes wax or scrapes patina.
 *
 * <p>{@link #FACING} is the side the dial faces; the wall is behind it.</p>
 */
public class BarometerBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    /** Model size in pixels, facing south (back on z = 0): the octagonal body is 12x12, 3.35 deep. */
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Map.of(
            Direction.NORTH, Block.box(2, 2, 12.6, 14, 14, 16),
            Direction.SOUTH, Block.box(2, 2, 0, 14, 14, 3.4),
            Direction.WEST, Block.box(12.6, 2, 2, 16, 14, 14),
            Direction.EAST, Block.box(0, 2, 2, 3.4, 14, 14)));

    /** Before 26.3 the wax-on level event played the sound itself; since 26.3 it only spawns particles. */
    private static final boolean WAX_EVENT_PLAYS_SOUND = hasField(net.minecraft.world.level.block.LevelEvent.class, "PARTICLES_AND_SOUND_WAX_ON");
    private static final int EVENT_WAX_ON = 3003;
    private static final int EVENT_WAX_OFF = 3004;
    private static final int EVENT_SCRAPE = 3005;

    private final int stage;
    private final boolean waxed;
    /** Blocks are no longer serialized with codecs since 26.3; 26.1 and 26.2 still require one. */
    private final MapCodec<BarometerBlock> codec = MapCodec.unit(this);

    public BarometerBlock(int stage, boolean waxed, Properties properties) {
        super(properties);
        this.stage = stage;
        this.waxed = waxed;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    // No @Override: the method only exists in Minecraft 26.1 and 26.2.
    public MapCodec<? extends BarometerBlock> codec() {
        return codec;
    }

    /** Copper stage, 0 = unaffected .. 3 = oxidized. */
    public int stage() {
        return stage;
    }

    public boolean waxed() {
        return waxed;
    }

    // ---- Placement: on walls only, like a wall torch -------------------------------------------

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos support = pos.relative(facing.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, facing);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                state = state.setValue(FACING, direction.getOpposite());
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState,
                                     RandomSource random) {
        return directionToNeighbour.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    // ---- Block entity and comparator ---------------------------------------------------------------

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BarometerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, WIBlockEntities.BAROMETER.get(), BarometerBlockEntity::serverTick);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof BarometerBlockEntity barometer ? barometer.reading().signal() : 0;
    }

    // ---- Honeycomb and axe (in the block, so it works the same on every loader) -----------------

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.HONEYCOMB) && !waxed) {
            if (level instanceof ServerLevel serverLevel) {
                replace(serverLevel, pos, state, WIBlocks.barometer(stage, true));
                stack.consume(1, player);
                serverLevel.levelEvent(player, EVENT_WAX_ON, pos, 0);
                if (!WAX_EVENT_PLAYS_SOUND) {
                    serverLevel.playSound(player, pos, sound(SoundEvents.HONEYCOMB_WAX_ON), SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ItemTags.AXES)) {
            int scraped = CopperAging.previous(stage);
            if (waxed) {
                axe(level, pos, state, WIBlocks.barometer(stage, false), stack, player, hand, sound(SoundEvents.AXE_WAX_OFF), EVENT_WAX_OFF);
                return InteractionResult.SUCCESS;
            } else if (scraped >= 0) {
                axe(level, pos, state, WIBlocks.barometer(scraped, false), stack, player, hand, sound(SoundEvents.AXE_SCRAPE), EVENT_SCRAPE);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static void axe(Level level, BlockPos pos, BlockState state, BarometerBlock result, ItemStack axe, Player player,
                            InteractionHand hand, SoundEvent sound, int event) {
        if (level instanceof ServerLevel serverLevel) {
            replace(serverLevel, pos, state, result);
            serverLevel.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.levelEvent(player, event, pos, 0);
            axe.hurtAndBreak(1, player, hand);
        }
    }

    /**
     * Swaps this barometer for another stage or wax variant, keeping its facing and its block entity
     * data (the needle does not jump back).
     */
    static void replace(ServerLevel level, BlockPos pos, BlockState state, BarometerBlock result) {
        BarometerBlockEntity.Saved saved = level.getBlockEntity(pos) instanceof BarometerBlockEntity old ? old.save() : null;
        level.setBlockAndUpdate(pos, result.withPropertiesOf(state));
        if (saved != null && level.getBlockEntity(pos) instanceof BarometerBlockEntity fresh) {
            fresh.restore(saved);
        }
        level.updateNeighbourForOutputSignal(pos, result);
    }

    /** Some sound constants are {@code SoundEvent}s in 26.1 and registry holders in 26.3. */
    private static SoundEvent sound(Object constant) {
        return constant instanceof Holder<?> holder ? (SoundEvent) holder.value() : (SoundEvent) constant;
    }

    private static boolean hasField(Class<?> type, String name) {
        try {
            type.getField(name);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
