package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.WallInstrumentBlock;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.world.Exposure;
import io.github.alexkond12.weatherinstruments.world.WorldTemperature;
import io.github.alexkond12.weatherinstruments.world.WorldWind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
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
        functions.put("weather_vane_floor_placement", helper -> floorPlacement(helper, WIBlocks.WEATHER_VANE.get()));
        functions.put("weather_vane_signal", InstrumentGameTests::weatherVaneSignal);
        functions.put("anemometer_floor_placement", helper -> floorPlacement(helper, WIBlocks.ANEMOMETER.get()));
        functions.put("anemometer_storm_and_shelter", InstrumentGameTests::anemometerStormAndShelter);
        functions.put("wind_sock_floor_placement", helper -> floorPlacement(helper, WIBlocks.WIND_SOCK.get()));
        functions.put("wind_sock_signal", InstrumentGameTests::windSockSignal);
    }

    /** G20: the wind sock outputs 0, 5, 10 or 15, exactly the steady wind strength of the model. */
    private static void windSockSignal(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        BlockPos sock = new BlockPos(3, 1, 3);
        BlockPos comparator = new BlockPos(3, 1, 2);
        helper.setBlock(sock, WIBlocks.WIND_SOCK.get());
        comparator(helper, comparator, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            int signal = comparatorSignal(helper, comparator);
            int expected = Signals.windSock(WorldWind.steadyStrength(helper.getLevel(), helper.absolutePos(sock), 0.0F));
            WeatherInstruments.LOGGER.info("Game test: wind sock signal {}", signal);
            helper.assertTrue(signal == 0 || signal == 5 || signal == 10 || signal == 15, "wind sock signal " + signal + " is not 0/5/10/15");
            helper.assertValueEqual(signal, expected, "wind sock signal");
            helper.succeed();
        });
    }

    /**
     * G17: in a thunderstorm an anemometer under the sky outputs wind, one under a roof outputs 0.
     * The weather flags are fixed (cycle off); the smooth rain and thunder levels need about 100
     * ticks to reach full strength.
     */
    private static void anemometerStormAndShelter(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        helper.getLevel().getServer().setWeatherParameters(0, 6000, true, true);
        BlockPos open = new BlockPos(1, 1, 3);
        BlockPos sheltered = new BlockPos(5, 1, 3);
        helper.setBlock(open, WIBlocks.ANEMOMETER.get());
        helper.setBlock(sheltered, WIBlocks.ANEMOMETER.get());
        helper.setBlock(sheltered.above(), Blocks.STONE);
        comparator(helper, open.north(), Direction.SOUTH);
        comparator(helper, sheltered.north(), Direction.SOUTH);
        helper.runAfterDelay(120, () -> {
            int openSignal = comparatorSignal(helper, open.north());
            int shelteredSignal = comparatorSignal(helper, sheltered.north());
            WeatherInstruments.LOGGER.info("Game test: anemometer in a storm {} (open) / {} (sheltered)", openSignal, shelteredSignal);
            helper.assertTrue(openSignal > 0, "the anemometer under the sky should feel the storm");
            helper.assertValueEqual(shelteredSignal, 0, "sheltered anemometer");
            helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
            helper.succeed();
        });
    }

    // ---- G1: floor instruments stand on a block and break without it ------------------------------

    static void floorPlacement(GameTestHelper helper, Block block) {
        BlockPos support = new BlockPos(3, 1, 3);
        BlockPos above = support.above();
        helper.setBlock(support, Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(block.asItem(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.placeAt(player, stack, support, Direction.UP);
        helper.assertBlockPresent(block, above);
        helper.setBlock(support, Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            helper.assertBlockNotPresent(block, above);
            helper.assertItemEntityPresent(block.asItem(), above, 2.0);
            helper.succeed();
        });
    }

    /** G18: the comparator shows the compass point the wind comes from, from the deterministic model. */
    private static void weatherVaneSignal(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        BlockPos vane = new BlockPos(3, 1, 3);
        BlockPos comparator = new BlockPos(3, 1, 2);
        helper.setBlock(vane, WIBlocks.WEATHER_VANE.get());
        comparator(helper, comparator, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            ServerLevel level = helper.getLevel();
            helper.assertTrue(Exposure.openToSky(level, helper.absolutePos(vane)), "the test arena should be open to the sky");
            int signal = comparatorSignal(helper, comparator);
            WeatherInstruments.LOGGER.info("Game test: weather vane signal {}", signal);
            // The comparator lags two ticks behind; near a compass point border either side is right.
            int now = Signals.vane(WorldWind.at(level, helper.absolutePos(vane), 0.0F).directionRad());
            int before = Signals.vane(WorldWind.at(level, helper.absolutePos(vane), -3.0F).directionRad());
            helper.assertTrue(signal == now || signal == before,
                    "weather vane signal " + signal + ", wind says " + now + " (3 ticks ago " + before + ")");
            helper.succeed();
        });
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
