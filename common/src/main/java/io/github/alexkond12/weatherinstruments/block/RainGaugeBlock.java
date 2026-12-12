package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Contents;
import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Rain gauge (SPEC.md 5.5): collects rain and snow, dries up in fair weather. Buckets and bottles work
 * like on a cauldron. {@link #FACING} points the scale at the player who placed it.
 */
public class RainGaugeBlock extends FloorInstrumentBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final double[] OUTLINE = {3.6, 0, 3.6, 12.4, 14.8, 12.4};
    private static final double[] COLLISION = {3.6, 0, 3.6, 12.4, 14.8, 12.4};
    /** A bottle of water is this many levels (3 fill the gauge, like a cauldron). */
    private static final int BOTTLE = 5;
    /** A bucket of powder snow is about half of the gauge: 2 fill it, and 2 empty buckets take it all back. */
    private static final int SNOW_BUCKET = 8;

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
        int max = RainGaugeLogic.MAX_LEVEL;
        boolean water = amount == 0 || gauge.contents() == Contents.WATER;
        boolean snow = amount == 0 || gauge.contents() == Contents.SNOW;
        if (buckets && stack.is(Items.BUCKET)) {
            if (amount == max && gauge.contents() == Contents.WATER) {
                return fill(level, pos, player, hand, stack, gauge, 0, Contents.WATER,
                        new ItemStack(Items.WATER_BUCKET), SoundEvents.BUCKET_FILL);
            }
            // 15 levels are two buckets (8 + 7), so a bucket also takes the last 7.
            if (amount >= max - SNOW_BUCKET && gauge.contents() == Contents.SNOW) {
                return fill(level, pos, player, hand, stack, gauge, Math.max(0, amount - SNOW_BUCKET), Contents.SNOW,
                        new ItemStack(Items.POWDER_SNOW_BUCKET), SoundEvents.BUCKET_FILL_POWDER_SNOW);
            }
        }
        if (buckets && stack.is(Items.WATER_BUCKET) && water && amount < max) {
            return fill(level, pos, player, hand, stack, gauge, max, Contents.WATER,
                    new ItemStack(Items.BUCKET), SoundEvents.BUCKET_EMPTY);
        }
        if (buckets && stack.is(Items.POWDER_SNOW_BUCKET) && snow && amount < max) {
            return fill(level, pos, player, hand, stack, gauge, amount + SNOW_BUCKET, Contents.SNOW,
                    new ItemStack(Items.BUCKET), SoundEvents.BUCKET_EMPTY_POWDER_SNOW);
        }
        if (stack.is(Items.GLASS_BOTTLE) && amount >= BOTTLE && gauge.contents() == Contents.WATER) {
            return fill(level, pos, player, hand, stack, gauge, amount - BOTTLE, Contents.WATER,
                    PotionContents.createItemStack(Items.POTION, Potions.WATER), SoundEvents.BOTTLE_FILL);
        }
        if (stack.is(Items.POTION) && water && amount < max && isWater(stack)) {
            return fill(level, pos, player, hand, stack, gauge, amount + BOTTLE, Contents.WATER,
                    new ItemStack(Items.GLASS_BOTTLE), SoundEvents.BOTTLE_EMPTY);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static boolean isWater(ItemStack stack) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        return potion != null && potion.is(Potions.WATER);
    }

    /**
     * Swaps the held item for {@code result}, sets the new level (at once: the client shows hand-made
     * changes without the slow rain animation) and plays the cauldron sound.
     */
    private static InteractionResult fill(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack held,
                                          RainGaugeBlockEntity gauge, int newLevel, Contents contents, ItemStack result,
                                          SoundEvent sound) {
        if (level instanceof ServerLevel serverLevel) {
            boolean poured = newLevel > gauge.waterLevel();
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
            gauge.setWater(serverLevel, newLevel, contents);
            serverLevel.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.gameEvent(player, poured ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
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
