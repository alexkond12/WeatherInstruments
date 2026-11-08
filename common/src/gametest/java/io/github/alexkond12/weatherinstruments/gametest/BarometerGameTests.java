package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.BarometerBlock;
import io.github.alexkond12.weatherinstruments.block.BarometerLogic;
import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.block.entity.BarometerBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Barometer game tests (SPEC.md 14.3: G2-G10 and G21 for the barometer). The arena is
 * {@code weatherinstruments:empty7}: stone floor at y = 0, so blocks are placed at y = 1.
 *
 * <p>Layout used by most tests: a stone "wall" block at {@link #WALL}, the barometer on its north face
 * at {@link #BAROMETER} (dial facing north), a comparator reading it directly at {@link #COMPARATOR}
 * and one reading it through the wall at {@link #COMPARATOR_THROUGH_WALL}.</p>
 */
final class BarometerGameTests {
    static final BlockPos WALL = new BlockPos(3, 1, 3);
    static final BlockPos BAROMETER = new BlockPos(3, 1, 2);
    static final BlockPos COMPARATOR = new BlockPos(3, 1, 1);
    static final BlockPos COMPARATOR_THROUGH_WALL = new BlockPos(3, 1, 4);
    private static final int FRESH_HORIZON = 24000;

    private BarometerGameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> functions) {
        functions.put("barometer_wall_placement", helper -> wallPlacement(helper, WIBlocks.barometer(0, false)));
        functions.put("thermometer_wall_placement", helper -> wallPlacement(helper, WIBlocks.THERMOMETER.get()));
        functions.put("blocks_drop_themselves", BarometerGameTests::dropsItself);
        functions.put("barometer_honeycomb_waxes", BarometerGameTests::honeycombWaxes);
        functions.put("barometer_axe_scrapes", BarometerGameTests::axeScrapes);
        functions.put("barometer_oxidizes", BarometerGameTests::oxidizes);
        functions.put("barometer_signal_fresh", BarometerGameTests::signalFresh);
        functions.put("barometer_signal_oxidized", BarometerGameTests::signalOxidized);
        functions.put("barometer_signal_through_wall", BarometerGameTests::signalThroughWall);
        functions.put("barometer_signal_cycle_disabled", BarometerGameTests::signalCycleDisabled);
        functions.put("data_loaded", BarometerGameTests::dataLoaded);
    }

    // ---- G2: wall only, breaks with its support ----------------------------------------------

    static void wallPlacement(GameTestHelper helper, Block block) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(block.asItem(), 3);
        // The placement context reads the item from the player's hand, not from the stack passed in.
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        // On the floor and under a ceiling there is no wall to hang on: nothing is placed.
        BlockPos onFloor = new BlockPos(1, 1, 5);
        helper.placeAt(player, stack, onFloor.below(), Direction.UP);
        helper.assertBlockNotPresent(block, onFloor);
        BlockPos ceiling = new BlockPos(5, 3, 5);
        helper.setBlock(ceiling, Blocks.STONE);
        helper.placeAt(player, stack, ceiling, Direction.DOWN);
        helper.assertBlockNotPresent(block, ceiling.below());
        // On the north face of a wall block it hangs facing north.
        helper.setBlock(WALL, Blocks.STONE);
        helper.placeAt(player, stack, WALL, Direction.NORTH);
        helper.assertBlockPresent(block, BAROMETER);
        helper.assertValueEqual(helper.getBlockState(BAROMETER).getValue(BarometerBlock.FACING), Direction.NORTH, "facing");
        // Removing the wall breaks it and drops it.
        helper.setBlock(WALL, Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            helper.assertBlockNotPresent(block, BAROMETER);
            helper.assertItemEntityPresent(block.asItem(), BAROMETER, 2.0);
            helper.succeed();
        });
    }

    // ---- G3: every block of the mod drops exactly itself ---------------------------------------------

    private static void dropsItself(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        ServerLevel level = helper.getLevel();
        for (Block block : WIBlocks.all()) {
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(BarometerBlock.FACING)) {
                state = state.setValue(BarometerBlock.FACING, Direction.NORTH);
            }
            helper.setBlock(BAROMETER, state);
            level.destroyBlock(helper.absolutePos(BAROMETER), true);
            // EntityType.ITEM moved to EntityTypes in 26.3: look the drops up by class instead.
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BAROMETER)).inflate(2.0));
            helper.assertValueEqual(drops.size(), 1, block + " drops");
            helper.assertValueEqual(drops.get(0).getItem().getItem(), block.asItem(), block + " drop");
            helper.assertValueEqual(drops.get(0).getItem().getCount(), 1, block + " drop count");
            drops.forEach(ItemEntity::discard);
        }
        helper.succeed();
    }

    // ---- G4: honeycomb waxes -----------------------------------------------------------------------

    private static void honeycombWaxes(GameTestHelper helper) {
        hang(helper, WIBlocks.barometer(0, false));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HONEYCOMB));
        helper.useBlock(BAROMETER, player);
        helper.assertBlockPresent(WIBlocks.barometer(0, true), BAROMETER);
        helper.assertValueEqual(helper.getBlockState(BAROMETER).getValue(BarometerBlock.FACING), Direction.NORTH, "facing");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(), "the honeycomb was not used up");
        helper.succeed();
    }

    // ---- G5: an axe removes wax, then scrapes patina -----------------------------------------------

    private static void axeScrapes(GameTestHelper helper) {
        hang(helper, WIBlocks.barometer(1, true));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack axe = new ItemStack(Items.IRON_AXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);
        helper.useBlock(BAROMETER, player);
        helper.assertBlockPresent(WIBlocks.barometer(1, false), BAROMETER);
        helper.useBlock(BAROMETER, player);
        helper.assertBlockPresent(WIBlocks.barometer(0, false), BAROMETER);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 2, "axe damage");
        // Nothing left to scrape: the axe does nothing more.
        helper.useBlock(BAROMETER, player);
        helper.assertBlockPresent(WIBlocks.barometer(0, false), BAROMETER);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 2, "axe damage");
        helper.succeed();
    }

    // ---- G6: oxidation (own environment: no aging copper of other tests nearby) ----------------------

    private static void oxidizes(GameTestHelper helper) {
        BlockPos waxed = new BlockPos(1, 1, 2);
        hang(helper, WIBlocks.barometer(0, false));
        helper.setBlock(waxed.south(), Blocks.STONE);
        helper.setBlock(waxed, WIBlocks.barometer(0, true).defaultBlockState().setValue(BarometerBlock.FACING, Direction.NORTH));
        // Only this field is changed and put back: restoring a whole saved config could undo what
        // tests in other batches set in the meantime.
        float speed = WIConfig.get().oxidation.speedMultiplier;
        WIConfig.overrideForTests(c -> c.oxidation.speedMultiplier = 10.0F);
        for (int i = 0; i < 2000 && !(helper.getBlockState(BAROMETER).getBlock() == WIBlocks.barometer(CopperAging.OXIDIZED, false)); i++) {
            helper.randomTick(BAROMETER);
            helper.randomTick(waxed);
        }
        WIConfig.overrideForTests(c -> c.oxidation.speedMultiplier = speed);
        helper.assertBlockPresent(WIBlocks.barometer(CopperAging.OXIDIZED, false), BAROMETER);
        helper.assertBlockPresent(WIBlocks.barometer(0, true), waxed);
        helper.assertValueEqual(helper.getBlockState(BAROMETER).getValue(BarometerBlock.FACING), Direction.NORTH, "facing");
        helper.succeed();
    }

    // ---- G7-G10: comparator output (weather tests, each in its own environment) ------------------

    /** G7: rain in 200 ticks, fresh barometer: the comparator shows the forecast, then the next one. */
    private static void signalFresh(GameTestHelper helper) {
        setWeather(helper, 200);
        hang(helper, WIBlocks.barometer(0, false));
        comparator(helper, COMPARATOR, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            int ticks = helper.getLevel().getServer().getWeatherData().getRainTime();
            expectComparator(helper, COMPARATOR, Signals.barometer(ticks, FRESH_HORIZON), "before the rain");
            helper.assertTrue(comparatorSignal(helper, COMPARATOR) == 14, "a change in ~190 ticks of 24000 gives 14");
            // After the rain has started, the barometer shows the next known change (or nothing).
            helper.runAfterDelay(ticks + 10, () -> {
                helper.assertTrue(helper.getLevel().getServer().getWeatherData().isRaining(), "it should rain now");
                int expected = BarometerLogic.read(WeatherReader.read(helper.getLevel()), FRESH_HORIZON).signal();
                expectComparator(helper, COMPARATOR, expected, "during the rain");
                finish(helper);
            });
        });
    }

    /** G8: a change beyond the oxidized horizon (5000 > 2400 ticks) gives 0. */
    private static void signalOxidized(GameTestHelper helper) {
        setWeather(helper, 5000);
        hang(helper, WIBlocks.barometer(CopperAging.OXIDIZED, false));
        comparator(helper, COMPARATOR, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            expectComparator(helper, COMPARATOR, 0, "oxidized barometer, rain in 5000 ticks");
            BarometerBlockEntity barometer = helper.getBlockEntity(BAROMETER, BarometerBlockEntity.class);
            helper.assertValueEqual(barometer.reading().shown().id(), "clear", "needle");
            finish(helper);
        });
    }

    /** G9: comparator -> wall block -> barometer reads the same as a comparator right next to it. */
    private static void signalThroughWall(GameTestHelper helper) {
        setWeather(helper, 200);
        hang(helper, WIBlocks.barometer(0, false));
        comparator(helper, COMPARATOR, Direction.SOUTH);
        comparator(helper, COMPARATOR_THROUGH_WALL, Direction.NORTH);
        helper.runAfterDelay(10, () -> {
            int direct = comparatorSignal(helper, COMPARATOR);
            helper.assertTrue(direct > 0, "the direct comparator should read a forecast");
            expectComparator(helper, COMPARATOR_THROUGH_WALL, direct, "through the wall");
            finish(helper);
        });
    }

    /** G10: with the weather cycle off the barometer outputs 0. */
    private static void signalCycleDisabled(GameTestHelper helper) {
        setWeather(helper, 200);
        hang(helper, WIBlocks.barometer(0, false));
        comparator(helper, COMPARATOR, Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            expectComparator(helper, COMPARATOR, 0, "weather cycle off");
            finish(helper);
        });
    }

    // ---- G21: data -----------------------------------------------------------------------------------

    private static void dataLoaded(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        TagKey<Block> barometers = TagKey.create(Registries.BLOCK, WeatherInstruments.id("barometers"));
        TagKey<Block> instruments = TagKey.create(Registries.BLOCK, WeatherInstruments.id("instruments"));
        TagKey<Item> instrumentItems = TagKey.create(Registries.ITEM, WeatherInstruments.id("instruments"));
        for (Block block : WIBlocks.all()) {
            helper.assertTrue(block.asItem() != Items.AIR, block + " has no item");
            ResourceKey<LootTable> lootTable = block.getLootTable().orElseThrow();
            helper.assertTrue(server.reloadableRegistries().getLootTable(lootTable) != LootTable.EMPTY, "missing loot table " + lootTable);
            BlockState state = block.defaultBlockState();
            boolean glass = WIBlocks.STORM_GLASSES.blocks().contains(block);
            helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE) != glass, block + ": wrong pickaxe tag");
            helper.assertTrue(state.is(BlockTags.NEEDS_STONE_TOOL) != glass, block + ": wrong stone tool tag");
            helper.assertTrue(state.is(instruments), block + " is not in #instruments");
            helper.assertTrue(block.asItem().builtInRegistryHolder().is(instrumentItems), block + " item is not in #instruments");
        }
        for (Block block : WIBlocks.barometers()) {
            helper.assertTrue(block.defaultBlockState().is(barometers), block + " is not in #barometers");
        }
        for (String recipe : List.of("barometer", "waxed_barometer", "waxed_exposed_barometer", "waxed_weathered_barometer",
                "waxed_oxidized_barometer")) {
            ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key = ResourceKey.create(Registries.RECIPE, WeatherInstruments.id(recipe));
            helper.assertTrue(server.getRecipeManager().byKey(key).isPresent(), "missing recipe " + recipe);
        }
        // Recipe unlocks and the mod's tab (SPEC.md 9); wax_on and rain_catcher come from the overlay
        // of this version's data format, so this also checks that the build picked the right one.
        for (String advancement : List.of("recipes/redstone/barometer", "recipes/redstone/waxed_barometer",
                "root", "wax_on", "rain_catcher", "weather_station")) {
            helper.assertTrue(server.getAdvancements().get(WeatherInstruments.id(advancement)) != null, "missing advancement " + advancement);
        }
        helper.succeed();
    }

    // ---- Helpers -----------------------------------------------------------------------------------

    /**
     * The game test server updates instruments every tick, so tests need not wait for the default
     * interval. Checked on every use: tests in other batches may replace the config values (and the
     * config file is loaded after the game test mod starts, so it cannot be set once at start-up).
     */
    static void useFastUpdates() {
        if (WIConfig.get().updateIntervalTicks != 1) {
            WIConfig.overrideForTests(c -> c.updateIntervalTicks = 1);
        }
    }

    /** Wall block plus a barometer facing north on it. */
    private static void hang(GameTestHelper helper, Block barometer) {
        useFastUpdates();
        helper.setBlock(WALL, Blocks.STONE);
        helper.setBlock(BAROMETER, barometer.defaultBlockState().setValue(BarometerBlock.FACING, Direction.NORTH));
    }

    /** A comparator whose input (back) is the neighbour in {@code towardsInput}. */
    private static void comparator(GameTestHelper helper, BlockPos pos, Direction towardsInput) {
        helper.setBlock(pos, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, towardsInput));
    }

    private static int comparatorSignal(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, ComparatorBlockEntity.class).getOutputSignal();
    }

    private static void expectComparator(GameTestHelper helper, BlockPos pos, int expected, String what) {
        helper.assertValueEqual(comparatorSignal(helper, pos), expected, "comparator signal (" + what + ")");
    }

    /** Clear weather, rain in {@code rainTicks}, thunder far away. */
    private static void setWeather(GameTestHelper helper, int rainTicks) {
        WeatherData data = helper.getLevel().getServer().getWeatherData();
        data.setClearWeatherTime(0);
        data.setRaining(false);
        data.setThundering(false);
        data.setRainTime(rainTicks);
        data.setThunderTime(170000);
    }

    private static void finish(GameTestHelper helper) {
        helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
        helper.succeed();
    }
}
