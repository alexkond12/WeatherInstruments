package io.github.alexkond12.weatherinstruments.block;

import com.mojang.serialization.MapCodec;
import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Common base of every instrument: a block entity that the server updates every
 * {@code updateIntervalTicks} and that outputs a comparator signal (SPEC.md 3.3, 6).
 *
 * <p>Copper instruments (all but the wind sock) also have a {@link Copper} stage and wax, like vanilla
 * copper blocks: honeycomb waxes, an axe removes wax or scrapes off one stage of patina, and the plain
 * ones age ({@link WeatheringInstrument}). That lives here, so it works the same on every loader.</p>
 */
public abstract class InstrumentBlock extends BaseEntityBlock {
    /** Before 26.3 the wax-on level event played the sound itself; since 26.3 it only spawns particles. */
    private static final boolean WAX_EVENT_PLAYS_SOUND = hasField(net.minecraft.world.level.block.LevelEvent.class, "PARTICLES_AND_SOUND_WAX_ON");
    private static final int EVENT_WAX_ON = 3003;
    private static final int EVENT_WAX_OFF = 3004;
    private static final int EVENT_SCRAPE = 3005;

    /** Copper stage (0 = unaffected .. 3 = oxidized) and wax of a copper instrument, and its 8 blocks. */
    public record Copper(CopperFamily family, int stage, boolean waxed) {
    }

    /** Blocks are no longer serialized with codecs since 26.3; 26.1 and 26.2 still require one. */
    private final MapCodec<InstrumentBlock> codec = MapCodec.unit(this);
    private final @Nullable Copper copper;

    protected InstrumentBlock(Properties properties, @Nullable Copper copper) {
        super(properties);
        this.copper = copper;
    }

    // No @Override: the method only exists in Minecraft 26.1 and 26.2.
    public MapCodec<? extends InstrumentBlock> codec() {
        return codec;
    }

    /** Copper stage and wax, or {@code null} for an instrument that is not made of copper. */
    public @Nullable Copper copper() {
        return copper;
    }

    /** Copper stage 0..3; 0 for an instrument that is not made of copper. */
    public int copperStage() {
        return copper == null ? CopperAging.UNAFFECTED : copper.stage();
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

    // ---- Aging (plain copper instruments) -------------------------------------------------------

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return this instanceof WeatheringInstrument && copper != null && CopperAging.next(copper.stage()) >= 0;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this instanceof WeatheringInstrument weathering) {
            weathering.changeOverTime(state, level, pos, random);
        }
    }

    // ---- Honeycomb and axe -----------------------------------------------------------------------

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (copper != null && stack.is(Items.HONEYCOMB) && !copper.waxed()) {
            if (level instanceof ServerLevel serverLevel) {
                replace(serverLevel, pos, state, copper.family().block(copper.stage(), true));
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
        if (copper != null && stack.is(ItemTags.AXES)) {
            int scraped = CopperAging.previous(copper.stage());
            if (copper.waxed()) {
                axe(level, pos, state, copper.family().block(copper.stage(), false), stack, player, hand, sound(SoundEvents.AXE_WAX_OFF), EVENT_WAX_OFF);
                return InteractionResult.SUCCESS;
            } else if (scraped >= 0) {
                axe(level, pos, state, copper.family().block(scraped, false), stack, player, hand, sound(SoundEvents.AXE_SCRAPE), EVENT_SCRAPE);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static void axe(Level level, BlockPos pos, BlockState state, Block result, ItemStack axe, Player player,
                            InteractionHand hand, SoundEvent sound, int event) {
        if (level instanceof ServerLevel serverLevel) {
            replace(serverLevel, pos, state, result);
            serverLevel.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);   // to every player, see above
            serverLevel.levelEvent(null, event, pos, 0);
            axe.hurtAndBreak(1, player, hand);
        }
    }

    /**
     * Swaps an instrument for another copper stage or wax variant, keeping its block state properties
     * (facing) and all of its block entity data (forecast, water level, crystals, wind direction).
     */
    public static void replace(ServerLevel level, BlockPos pos, BlockState state, Block result) {
        CompoundTag data = level.getBlockEntity(pos) instanceof InstrumentBlockEntity old ? old.saveCustomOnly(level.registryAccess()) : null;
        level.setBlockAndUpdate(pos, result.withPropertiesOf(state));
        if (data != null && level.getBlockEntity(pos) instanceof InstrumentBlockEntity fresh) {
            fresh.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data));
            fresh.setChanged();
            level.sendBlockUpdated(pos, fresh.getBlockState(), fresh.getBlockState(), Block.UPDATE_CLIENTS);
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
