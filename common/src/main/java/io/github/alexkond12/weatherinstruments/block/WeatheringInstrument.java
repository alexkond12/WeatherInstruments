package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * A plain (unwaxed) copper instrument: ages by random tick exactly like vanilla copper blocks
 * (SPEC.md 4.4). It is a vanilla {@link ChangeOverTimeBlock} with the copper
 * {@link WeatheringCopper.WeatherState}, so it takes part in the same neighbour check as copper
 * blocks: copper nearby that is less weathered stops it, more weathered copper speeds it up.
 * Waxed instruments do not implement it, like waxed vanilla copper, so they do not count as
 * neighbours. Implemented by the small {@code Weathering} subclass of each instrument block;
 * {@link InstrumentBlock} does the random ticks.
 */
public interface WeatheringInstrument extends ChangeOverTimeBlock<WeatheringCopper.WeatherState> {
    /** Vanilla: every copper block ages on average once per in-game day (ChangeOverTimeBlock#changeOverTime). */
    float VANILLA_CHANCE = 0.05688889F;

    InstrumentBlock.Copper copper();

    @Override
    default WeatheringCopper.WeatherState getAge() {
        return WeatheringCopper.WeatherState.values()[copper().stage()];
    }

    @Override
    default float getChanceModifier() {
        // Same as WeatheringCopper#getChanceModifier.
        return copper().stage() == CopperAging.UNAFFECTED ? 0.75F : 1.0F;
    }

    @Override
    default Optional<BlockState> getNext(BlockState state) {
        int next = CopperAging.next(copper().stage());
        return next < 0 ? Optional.empty() : Optional.of(copper().family().block(next, false).withPropertiesOf(state));
    }

    /**
     * The vanilla algorithm with the config switch and speed multiplier, and keeping the block entity
     * data when the block changes.
     */
    @Override
    default void changeOverTime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        WIConfig.Oxidation oxidation = WIConfig.get().oxidation;
        if (!oxidation.enabled || random.nextFloat() >= VANILLA_CHANCE * oxidation.speedMultiplier) {
            return;
        }
        this.getNextState(state, level, pos, random).ifPresent(next -> InstrumentBlock.replace(level, pos, state, next.getBlock()));
    }
}
