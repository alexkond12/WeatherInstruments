package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.block.WallInstrumentBlock;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.world.WorldTemperature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Game tests of the instruments added in milestone M3 (SPEC.md 14.3). Same arena and layout as
 * {@link BarometerGameTests}: wall block, instrument on its north face, comparator in front.
 */
final class InstrumentGameTests {
    private static final BlockPos WALL = BarometerGameTests.WALL;
    private static final BlockPos INSTRUMENT = BarometerGameTests.BAROMETER;
    private static final BlockPos COMPARATOR = BarometerGameTests.COMPARATOR;

    private InstrumentGameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> functions) {
        functions.put("thermometer_signal", InstrumentGameTests::thermometerSignal);
    }

    /** G19: the comparator shows the temperature of the test world's biome. */
    private static void thermometerSignal(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        helper.setBlock(WALL, Blocks.STONE);
        helper.setBlock(INSTRUMENT, WIBlocks.THERMOMETER.get().defaultBlockState().setValue(WallInstrumentBlock.FACING, Direction.NORTH));
        comparator(helper, COMPARATOR, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            float temperature = WorldTemperature.at(helper.getLevel(), helper.absolutePos(INSTRUMENT));
            int expected = Signals.thermometer(temperature);
            helper.assertValueEqual(comparatorSignal(helper, COMPARATOR), expected, "thermometer signal (T = " + temperature + ")");
            helper.succeed();
        });
    }

    static void comparator(GameTestHelper helper, BlockPos pos, Direction towardsInput) {
        helper.setBlock(pos, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, towardsInput));
    }

    static int comparatorSignal(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, ComparatorBlockEntity.class).getOutputSignal();
    }
}
