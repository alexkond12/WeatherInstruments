package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.WallInstrumentBlock;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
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
        functions.put("rain_gauge_floor_placement", helper -> floorPlacement(helper, WIBlocks.RAIN_GAUGE.get()));
        functions.put("rain_gauge_fills_in_rain", helper -> rainGaugeInRain(helper, false));
        functions.put("rain_gauge_sheltered_from_rain", helper -> rainGaugeInRain(helper, true));
        functions.put("rain_gauge_evaporates", InstrumentGameTests::rainGaugeEvaporates);
        functions.put("rain_gauge_bucket", InstrumentGameTests::rainGaugeBucket);
        functions.put("rain_gauge_bottle", InstrumentGameTests::rainGaugeBottle);
        functions.put("rain_gauge_pour_water", InstrumentGameTests::rainGaugePourWater);
        functions.put("rain_gauge_powder_snow", InstrumentGameTests::rainGaugePowderSnow);
        functions.put("storm_glass_floor_placement", helper -> floorPlacement(helper, WIBlocks.STORM_GLASS.get()));
        functions.put("storm_glass_signal", InstrumentGameTests::stormGlassSignal);
        functions.put("storm_glass_cycle_disabled", InstrumentGameTests::stormGlassCycleDisabled);
    }

    /** G11: the storm glass says which weather is coming: clear 0, rain 8, storm 15. */
    private static void stormGlassSignal(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        BlockPos glass = new BlockPos(3, 1, 3);
        BlockPos comparator = new BlockPos(3, 1, 2);
        helper.setBlock(glass, WIBlocks.STORM_GLASS.get());
        comparator(helper, comparator, Direction.SOUTH);
        var data = helper.getLevel().getServer().getWeatherData();
        // Clear, rain far beyond the 12000-tick horizon: shows clear.
        weather(data, false, false, 50000, 170000);
        helper.runAfterDelay(5, () -> {
            helper.assertValueEqual(comparatorSignal(helper, comparator), 0, "storm glass, clear ahead");
            // Rain in 1000 ticks: shows rain.
            weather(data, false, false, 1000, 170000);
            helper.runAfterDelay(5, () -> {
                helper.assertValueEqual(comparatorSignal(helper, comparator), 8, "storm glass, rain ahead");
                // Raining, thunder in 500 ticks: shows the storm.
                weather(data, true, false, 9000, 500);
                helper.runAfterDelay(5, () -> {
                    helper.assertValueEqual(comparatorSignal(helper, comparator), 15, "storm glass, storm ahead");
                    helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
                    helper.succeed();
                });
            });
        });
    }

    /** G10 for the storm glass: with the weather cycle off it outputs 0 (clear stays clear). */
    private static void stormGlassCycleDisabled(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        BlockPos glass = new BlockPos(3, 1, 3);
        BlockPos comparator = new BlockPos(3, 1, 2);
        weather(helper.getLevel().getServer().getWeatherData(), false, false, 200, 170000);
        helper.setBlock(glass, WIBlocks.STORM_GLASS.get());
        comparator(helper, comparator, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            helper.assertValueEqual(comparatorSignal(helper, comparator), 0, "storm glass, weather cycle off");
            helper.succeed();
        });
    }

    static void weather(net.minecraft.world.level.saveddata.WeatherData data, boolean raining, boolean thundering,
                                int rainTime, int thunderTime) {
        data.setClearWeatherTime(0);
        data.setRaining(raining);
        data.setThundering(thundering);
        data.setRainTime(rainTime);
        data.setThunderTime(thunderTime);
    }

    private static final BlockPos GAUGE = new BlockPos(3, 1, 3);
    private static final BlockPos GAUGE_COMPARATOR = new BlockPos(3, 1, 2);

    private static RainGaugeBlockEntity gauge(GameTestHelper helper) {
        return helper.getBlockEntity(GAUGE, RainGaugeBlockEntity.class);
    }

    /** G12 (open sky: fills to 15, comparator 15) and G13 (under a roof: stays empty). */
    private static void rainGaugeInRain(GameTestHelper helper, boolean roof) {
        BarometerGameTests.useFastUpdates();
        WIConfig.overrideForTests(c -> c.rainGauge.fillTicksRain = 1);
        helper.getLevel().getServer().setWeatherParameters(0, 6000, true, false);
        setBiome(helper, "minecraft:plains"); // the test world has random biomes, some without rain
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        if (roof) {
            helper.setBlock(GAUGE.above(2), Blocks.STONE);
        }
        comparator(helper, GAUGE_COMPARATOR, Direction.SOUTH);
        // The smooth rain level needs ~20 ticks before vanilla counts it as raining.
        helper.runAfterDelay(80, () -> {
            BlockPos above = helper.absolutePos(GAUGE).above();
            WeatherInstruments.LOGGER.info("Game test: rain gauge biome {}, precipitation {}, raining {}, rain level {}",
                    helper.getLevel().getBiome(above).unwrapKey().map(Object::toString).orElse("?"),
                    helper.getLevel().precipitationAt(above), helper.getLevel().isRaining(), helper.getLevel().getRainLevel(1.0F));
            WIConfig.overrideForTests(c -> c.rainGauge.fillTicksRain = 600);
            helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
            int expected = roof ? 0 : 15;
            helper.assertValueEqual(gauge(helper).waterLevel(), expected, "rain gauge level");
            helper.assertValueEqual(comparatorSignal(helper, GAUGE_COMPARATOR), expected, "rain gauge comparator");
            helper.succeed();
        });
    }

    /** G14: no rain, fast evaporation, starting full: dries up to 0. */
    private static void rainGaugeEvaporates(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        WIConfig.overrideForTests(c -> {
            c.rainGauge.evaporateTicksDay = 1;
            c.rainGauge.evaporateTicksNight = 1;
        });
        helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
        // No precipitation at all: the smooth rain level of an earlier rain test may still be fading.
        setBiome(helper, "minecraft:desert");
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        gauge(helper).setWater(helper.getLevel(), 15, RainGaugeLogic.Contents.WATER);
        helper.runAfterDelay(40, () -> {
            WIConfig.overrideForTests(c -> {
                c.rainGauge.evaporateTicksDay = 2400;
                c.rainGauge.evaporateTicksNight = 6000;
            });
            helper.assertValueEqual(gauge(helper).waterLevel(), 0, "rain gauge level");
            helper.succeed();
        });
    }

    /** G15: an empty bucket takes a full gauge. */
    private static void rainGaugeBucket(GameTestHelper helper) {
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        gauge(helper).setWater(helper.getLevel(), 15, RainGaugeLogic.Contents.WATER);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.WATER_BUCKET), "the player should hold a water bucket");
        helper.assertValueEqual(gauge(helper).waterLevel(), 0, "rain gauge level");
        helper.succeed();
    }

    /** G16: a glass bottle takes 5 levels of water. */
    private static void rainGaugeBottle(GameTestHelper helper) {
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        gauge(helper).setWater(helper.getLevel(), 7, RainGaugeLogic.Contents.WATER);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.POTION), "the player should hold a water bottle");
        helper.assertValueEqual(gauge(helper).waterLevel(), 2, "rain gauge level");
        helper.succeed();
    }

    /** Water bottles add 5 levels each (3 fill the gauge); water does not go onto snow. */
    private static void rainGaugePourWater(GameTestHelper helper) {
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int bottle = 1; bottle <= 3; bottle++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION, Potions.WATER));
            helper.useBlock(GAUGE, player);
            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.GLASS_BOTTLE), "an empty bottle is left");
            helper.assertValueEqual(gauge(helper).waterLevel(), 5 * bottle, "level after " + bottle + " bottles");
        }
        gauge(helper).setWater(helper.getLevel(), 4, RainGaugeLogic.Contents.SNOW);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.WATER_BUCKET), "water is not poured onto snow");
        helper.assertValueEqual(gauge(helper).waterLevel(), 4, "snow level");
        helper.succeed();
    }

    /** A powder snow bucket is 8 levels: two fill the gauge and two empty buckets take it all back (8, then 7). */
    private static void rainGaugePowderSnow(GameTestHelper helper) {
        helper.setBlock(GAUGE, WIBlocks.RAIN_GAUGE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int bucket = 1; bucket <= 2; bucket++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POWDER_SNOW_BUCKET));
            helper.useBlock(GAUGE, player);
            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.BUCKET), "an empty bucket is left");
        }
        helper.assertValueEqual(gauge(helper).waterLevel(), 15, "level after 2 buckets");
        helper.assertValueEqual(gauge(helper).contents(), RainGaugeLogic.Contents.SNOW, "contents");
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.POWDER_SNOW_BUCKET), "the bucket takes snow");
        helper.assertValueEqual(gauge(helper).waterLevel(), 7, "level after taking a bucket");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.POWDER_SNOW_BUCKET), "the second bucket takes the rest");
        helper.assertValueEqual(gauge(helper).waterLevel(), 0, "level after taking two buckets");
        gauge(helper).setWater(helper.getLevel(), 6, RainGaugeLogic.Contents.SNOW);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.useBlock(GAUGE, player);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.BUCKET), "6 levels are not a bucket");
        helper.succeed();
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
            float steady = WorldWind.steadyStrength(helper.getLevel(), helper.absolutePos(sock), 0.0F);
            int expected = Signals.windSock(steady);
            WeatherInstruments.LOGGER.info("Game test: wind sock signal {} (steady strength {})", signal, steady);
            helper.assertTrue(signal == 0 || signal == 5 || signal == 10 || signal == 15, "wind sock signal " + signal + " is not 0/5/10/15");
            // The comparator lags two ticks behind; near a step border (0/5, 5/10, 10/15) either side is right.
            float fromBorder = Math.abs(steady * 3.0F - (float) Math.floor(steady * 3.0F) - 0.5F);
            if (fromBorder > 0.05F) {
                helper.assertValueEqual(signal, expected, "wind sock signal");
            } else {
                helper.assertTrue(Math.abs(signal - expected) == 5 || signal == expected, "wind sock signal " + signal + ", expected about " + expected);
            }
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

    /** Sets the biome of the whole arena, with the vanilla /fillbiome command. */
    static void setBiome(GameTestHelper helper, String biome) {
        BlockPos from = helper.absolutePos(BlockPos.ZERO);
        BlockPos to = helper.absolutePos(new BlockPos(6, 6, 6));
        var server = helper.getLevel().getServer();
        String command = String.format(java.util.Locale.ROOT, "fillbiome %d %d %d %d %d %d %s",
                Math.min(from.getX(), to.getX()), Math.min(from.getY(), to.getY()), Math.min(from.getZ(), to.getZ()),
                Math.max(from.getX(), to.getX()), Math.max(from.getY(), to.getY()), Math.max(from.getZ(), to.getZ()), biome);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(helper.getLevel()).withSuppressedOutput(), command);
    }

    static void comparator(GameTestHelper helper, BlockPos pos, Direction towardsInput) {
        helper.setBlock(pos, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, towardsInput));
    }

    static int comparatorSignal(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, ComparatorBlockEntity.class).getOutputSignal();
    }
}
