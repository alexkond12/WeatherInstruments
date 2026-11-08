package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Contents;
import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Rain gauge (SPEC.md 5.5): collects rain and snow, dries up in fair weather. Buckets and bottles work
 * like on a cauldron. {@link #FACING} points the scale at the player who placed it.
 */
public class RainGaugeBlock extends FloorInstrumentBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final double[] OUTLINE = {3.6, 0, 3.6, 12.4, 14.8, 12.4};
    private static final double[] COLLISION = {3.6, 0, 3.6, 12.4, 14.8, 12.4};
    /** A glass bottle takes this many levels. */
    private static final int BOTTLE = 5;

    public RainGaugeBlock(Copper copper, Properties properties) {
        super(properties, OUTLINE, COLLISION, copper);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.RAIN_GAUGE.get();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RainGaugeBlockEntity gauge)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        boolean buckets = WIConfig.get().rainGauge.allowBuckets;
        int amount = gauge.waterLevel();
        Contents contents = gauge.contents();
        if (buckets && stack.is(Items.BUCKET) && amount == RainGaugeLogic.MAX_LEVEL) {
            boolean snow = contents == Contents.SNOW;
            return take(level, pos, player, hand, stack, gauge, 0,
                    new ItemStack(snow ? Items.POWDER_SNOW_BUCKET : Items.WATER_BUCKET),
                    snow ? SoundEvents.BUCKET_FILL_POWDER_SNOW : SoundEvents.BUCKET_FILL);
        }
        if (stack.is(Items.GLASS_BOTTLE) && amount >= BOTTLE && contents == Contents.WATER) {
            return take(level, pos, player, hand, stack, gauge, amount - BOTTLE,
                    PotionContents.createItemStack(Items.POTION, Potions.WATER), SoundEvents.BOTTLE_FILL);
        }
        if (buckets && stack.is(Items.WATER_BUCKET) && amount < RainGaugeLogic.MAX_LEVEL) {
            return take(level, pos, player, hand, stack, gauge, RainGaugeLogic.MAX_LEVEL,
                    new ItemStack(Items.BUCKET), SoundEvents.BUCKET_EMPTY);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    /** Swaps the held item for {@code result}, sets the new level and plays the cauldron-like sound. */
    private static InteractionResult take(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack held,
                                          RainGaugeBlockEntity gauge, int newLevel, ItemStack result, SoundEvent sound) {
        if (level instanceof ServerLevel serverLevel) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
            Contents contents = newLevel == RainGaugeLogic.MAX_LEVEL && result.is(Items.BUCKET) ? Contents.WATER : gauge.contents();
            gauge.setWater(serverLevel, newLevel, newLevel == 0 ? Contents.WATER : contents);
            serverLevel.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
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

    /** A plain rain gauge that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends RainGaugeBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
