package io.github.alexkond12.weatherinstruments.gametest;

import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.CopperFamily;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.block.WallInstrumentBlock;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static io.github.alexkond12.weatherinstruments.gametest.InstrumentGameTests.comparator;
import static io.github.alexkond12.weatherinstruments.gametest.InstrumentGameTests.comparatorSignal;
import static io.github.alexkond12.weatherinstruments.gametest.InstrumentGameTests.weather;

/**
 * Copper stages of the other instruments (the barometer has its own tests, G4-G6): waxing, scraping
 * and aging work like on the barometer and keep the block entity data; the storm glass sees less
 * far ahead as it ages. The arena is {@code weatherinstruments:empty7} (stone floor at y = 0).
 */
final class CopperGameTests {
    /** The copper instruments besides the barometer. */
    private static final List<CopperFamily> FAMILIES = List.of(WIBlocks.THERMOMETERS, WIBlocks.WEATHER_VANES,
            WIBlocks.ANEMOMETERS, WIBlocks.RAIN_GAUGES, WIBlocks.STORM_GLASSES);
    private static final BlockPos POS = new BlockPos(3, 1, 2);

    private CopperGameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> functions) {
        functions.put("thermometer_wax_and_scrape", helper -> waxAndScrape(helper, WIBlocks.THERMOMETERS));
        functions.put("weather_vane_wax_and_scrape", helper -> waxAndScrape(helper, WIBlocks.WEATHER_VANES));
        functions.put("anemometer_wax_and_scrape", helper -> waxAndScrape(helper, WIBlocks.ANEMOMETERS));
        functions.put("rain_gauge_wax_and_scrape", helper -> waxAndScrape(helper, WIBlocks.RAIN_GAUGES));
        functions.put("storm_glass_wax_and_scrape", helper -> waxAndScrape(helper, WIBlocks.STORM_GLASSES));
        functions.put("copper_instruments_oxidize", CopperGameTests::oxidize);
        functions.put("storm_glass_stage_horizon", CopperGameTests::stormGlassHorizon);
    }

    /**
     * Honeycomb on an exposed instrument waxes it; an axe removes the wax, then scrapes it back to
     * fresh copper, then does nothing. The block entity data (here: water in the rain gauge) survives.
     */
    private static void waxAndScrape(GameTestHelper helper, CopperFamily family) {
        BarometerGameTests.useFastUpdates();
        place(helper, POS, family.block(1, false));
        if (helper.getBlockEntity(POS, BlockEntity.class) instanceof RainGaugeBlockEntity gauge) {
            gauge.setWater(helper.getLevel(), 7, RainGaugeLogic.Contents.WATER);
        }
        CompoundTag data = data(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HONEYCOMB));
        helper.useBlock(POS, player);
        expect(helper, family.block(1, true), data, "after waxing");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(), "the honeycomb was not used up");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        helper.useBlock(POS, player);
        expect(helper, family.block(1, false), data, "after removing the wax");
        helper.useBlock(POS, player);
        expect(helper, family.block(0, false), data, "after scraping");
        helper.useBlock(POS, player);
        expect(helper, family.block(0, false), data, "with nothing left to scrape");
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 2, "axe damage");
        helper.succeed();
    }

    /** Plain instruments age to oxidized copper by random ticks; a waxed one stays (own environment). */
    private static void oxidize(GameTestHelper helper) {
        BlockPos waxed = new BlockPos(5, 1, 4);
        place(helper, waxed, WIBlocks.THERMOMETERS.block(0, true));
        for (int i = 0; i < FAMILIES.size(); i++) {
            place(helper, new BlockPos(1 + i, 1, 1), FAMILIES.get(i).block(0, false));
        }
        // Only this field is changed and put back (see BarometerGameTests#oxidizes).
        float speed = WIConfig.get().oxidation.speedMultiplier;
        WIConfig.overrideForTests(c -> c.oxidation.speedMultiplier = 10.0F);
        for (int round = 0; round < 3000; round++) {
            for (int i = 0; i < FAMILIES.size(); i++) {
                helper.randomTick(new BlockPos(1 + i, 1, 1));
            }
            helper.randomTick(waxed);
        }
        WIConfig.overrideForTests(c -> c.oxidation.speedMultiplier = speed);
        for (int i = 0; i < FAMILIES.size(); i++) {
            helper.assertBlockPresent(FAMILIES.get(i).block(CopperAging.OXIDIZED, false), new BlockPos(1 + i, 1, 1));
        }
        helper.assertBlockPresent(WIBlocks.THERMOMETERS.block(0, true), waxed);
        helper.succeed();
    }

    /** Rain in 5000 ticks: a fresh storm glass (12000-tick horizon) shows it, an oxidized one (1200) not yet. */
    private static void stormGlassHorizon(GameTestHelper helper) {
        BarometerGameTests.useFastUpdates();
        BlockPos fresh = new BlockPos(2, 1, 3);
        BlockPos oxidized = new BlockPos(4, 1, 3);
        weather(helper.getLevel().getServer().getWeatherData(), false, false, 5000, 170000);
        helper.setBlock(fresh, WIBlocks.STORM_GLASSES.block(0, false));
        helper.setBlock(oxidized, WIBlocks.STORM_GLASSES.block(CopperAging.OXIDIZED, true));
        comparator(helper, fresh.north(), Direction.SOUTH);
        comparator(helper, oxidized.north(), Direction.SOUTH);
        helper.runAfterDelay(10, () -> {
            helper.assertValueEqual(comparatorSignal(helper, fresh.north()), 8, "fresh storm glass, rain within its horizon");
            helper.assertValueEqual(comparatorSignal(helper, oxidized.north()), 0, "oxidized storm glass, rain beyond its horizon");
            helper.getLevel().getServer().setWeatherParameters(0, 0, false, false);
            helper.succeed();
        });
    }

    // ---- Helpers ---------------------------------------------------------------------------------

    /** Places an instrument; a wall instrument hangs on a stone block south of it, facing north. */
    private static void place(GameTestHelper helper, BlockPos pos, Block block) {
        BlockState state = block.defaultBlockState();
        if (block instanceof WallInstrumentBlock) {
            helper.setBlock(pos.south(), Blocks.STONE);
            state = state.setValue(WallInstrumentBlock.FACING, Direction.NORTH);
        }
        helper.setBlock(pos, state);
    }

    private static CompoundTag data(GameTestHelper helper) {
        return helper.getBlockEntity(POS, BlockEntity.class)
                .saveCustomOnly(helper.getLevel().registryAccess());
    }

    private static void expect(GameTestHelper helper, Block block, CompoundTag data, String when) {
        helper.assertBlockPresent(block, POS);
        helper.assertValueEqual(data(helper), data, "block entity data " + when);
        if (block instanceof WallInstrumentBlock) {
            helper.assertValueEqual(helper.getBlockState(POS).getValue(WallInstrumentBlock.FACING), Direction.NORTH, "facing " + when);
        }
    }
}
