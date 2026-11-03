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
 * An unwaxed barometer: ages by random tick exactly like vanilla copper blocks (SPEC.md 4.4). It is a
 * vanilla {@link ChangeOverTimeBlock} with the copper {@link WeatheringCopper.WeatherState}, so it takes
 * part in the same neighbour check as copper blocks: copper nearby that is less weathered stops it,
 * more weathered copper speeds it up. Waxed barometers are plain {@link BarometerBlock}s, like waxed
 * vanilla copper, and do not count as neighbours.
 */
public class WeatheringBarometerBlock extends BarometerBlock implements ChangeOverTimeBlock<WeatheringCopper.WeatherState> {
    /** Vanilla: every copper block ages on average once per in-game day (ChangeOverTimeBlock#changeOverTime). */
    private static final float VANILLA_CHANCE = 0.05688889F;

    public WeatheringBarometerBlock(int stage, Properties properties) {
        super(stage, false, properties);
    }

    @Override
    public WeatheringCopper.WeatherState getAge() {
        return WeatheringCopper.WeatherState.values()[stage()];
    }

    @Override
    public float getChanceModifier() {
        // Same as WeatheringCopper#getChanceModifier.
        return stage() == CopperAging.UNAFFECTED ? 0.75F : 1.0F;
    }

    @Override
    public Optional<BlockState> getNext(BlockState state) {
        int next = CopperAging.next(stage());
        return next < 0 ? Optional.empty() : Optional.of(WIBlocks.barometer(next, false).withPropertiesOf(state));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return CopperAging.next(stage()) >= 0;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.changeOverTime(state, level, pos, random);
    }

    /**
     * The vanilla algorithm with the config switch and speed multiplier, and keeping the block entity
     * data when the block changes.
     */
    @Override
    public void changeOverTime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        WIConfig.Oxidation oxidation = WIConfig.get().oxidation;
        if (!oxidation.enabled || random.nextFloat() >= VANILLA_CHANCE * oxidation.speedMultiplier) {
            return;
        }
        this.getNextState(state, level, pos, random).ifPresent(next ->
                replace(level, pos, state, (BarometerBlock) next.getBlock()));
    }
}
