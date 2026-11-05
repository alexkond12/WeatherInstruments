package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.BarometerBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Barometer (SPEC.md 5.1): hangs on a wall like a wall torch, shows the coming weather with a needle
 * and outputs it to comparators. There are 8 blocks: 4 copper stages, each plain and waxed. The plain
 * ones age ({@link WeatheringBarometerBlock}); honeycomb waxes, an axe removes wax or scrapes patina.
 *
 * <p>{@link #FACING} is the side the dial faces; the wall is behind it.</p>
 */
public class BarometerBlock extends WallInstrumentBlock {
    /** Outline in pixels, facing south (back on z = 0): the octagonal body is 12x12, with glass 3.35 deep. */
    private static final double[] BOX = {2, 2, 0, 14, 14, 3.4};

    /** Before 26.3 the wax-on level event played the sound itself; since 26.3 it only spawns particles. */
    private static final boolean WAX_EVENT_PLAYS_SOUND = hasField(net.minecraft.world.level.block.LevelEvent.class, "PARTICLES_AND_SOUND_WAX_ON");
    private static final int EVENT_WAX_ON = 3003;
    private static final int EVENT_WAX_OFF = 3004;
    private static final int EVENT_SCRAPE = 3005;

    private final int stage;
    private final boolean waxed;

    public BarometerBlock(int stage, boolean waxed, Properties properties) {
        super(properties, BOX);
        this.stage = stage;
        this.waxed = waxed;
    }

    /** Copper stage, 0 = unaffected .. 3 = oxidized. */
    public int stage() {
        return stage;
    }

    public boolean waxed() {
        return waxed;
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.BAROMETER.get();
    }

    // ---- Honeycomb and axe (in the block, so it works the same on every loader) -----------------

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.HONEYCOMB) && !waxed) {
            if (level instanceof ServerLevel serverLevel) {
                replace(serverLevel, pos, state, WIBlocks.barometer(stage, true));
                stack.consume(1, player);
                // Sent to every player including this one (null): only the server runs this, so the
                // client does not play the effects itself like it does for vanilla copper.
                serverLevel.levelEvent(null, EVENT_WAX_ON, pos, 0);
                if (!WAX_EVENT_PLAYS_SOUND) {
                    serverLevel.playSound(null, pos, sound(SoundEvents.HONEYCOMB_WAX_ON), SoundSource.BLOCKS, 1.0F, 1.0F);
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
            serverLevel.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);   // to every player, see above
            serverLevel.levelEvent(null, event, pos, 0);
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
