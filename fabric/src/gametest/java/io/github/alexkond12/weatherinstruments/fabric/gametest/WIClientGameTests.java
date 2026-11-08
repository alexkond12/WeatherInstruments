package io.github.alexkond12.weatherinstruments.fabric.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.client.screen.ClientConfigScreen;
import io.github.alexkond12.weatherinstruments.compat.InstrumentInfo;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import io.github.alexkond12.weatherinstruments.item.WIItems;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Client game test with screenshots (SPEC.md 14.4): starts a real client, builds scenes with commands
 * and checks the screenshots for missing textures and the client log for missing models, textures
 * and translations. Only uses the parts of the Fabric client game test API that are the same on
 * 26.1.2, 26.2 and 26.3.
 */
public final class WIClientGameTests implements FabricClientGameTest {
    /** Superflat surface: the first air block above the grass. */
    private static final int Y = -60;
    private static final float EYE = 1.62F;
    /** Pixels of the "missing texture" magenta tolerated before the test fails (none expected). */
    private static final int MAX_MISSING_TEXTURE_PIXELS = 0;
    private static final String[] STAGE_PREFIXES = {"", "exposed_", "weathered_", "oxidized_"};
    private static final String[] STAGE_NAMES = {"unaffected", "exposed", "weathered", "oxidized"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            // F1 like a player: hiding the HUD works differently in 26.1 and 26.2+, the key does not
            // (its code differs too, which is why it comes from the InputConstants of each version).
            context.getInput().pressKey(InputConstants.KEY_F1);
            command(world, "time set noon");
            command(world, "weather clear");
            command(world, "gamerule minecraft:advance_time false");
            command(world, "gamerule minecraft:advance_weather false");
            command(world, "gamemode spectator @a");

            // The barometer hangs on the north side of a stone block and faces north.
            command(world, "setblock 0 " + Y + " 1 minecraft:stone");
            for (int stage = 0; stage < STAGE_PREFIXES.length; stage++) {
                command(world, "setblock 0 " + Y + " 0 weatherinstruments:" + STAGE_PREFIXES[stage] + "barometer[facing=north]");
                shoot(context, world, "barometer_" + STAGE_NAMES[stage] + "_front", 0.5, Y + 0.5, -0.75, 0.0F, 0.0F);
            }
            command(world, "setblock 0 " + Y + " 0 weatherinstruments:barometer[facing=north]");
            shoot(context, world, "barometer_front", 0.5, Y + 0.5, -0.75, 0.0F, 0.0F);
            shoot(context, world, "barometer_angle", -0.6, Y + 1.6, -1.0, -45.0F, 40.0F);
            shoot(context, world, "barometer_side", -0.9, Y + 0.5, 0.05, -90.0F, 0.0F);

            // Thermometer on the same wall: front, angle, then in a cold and a hot biome.
            command(world, "setblock 0 " + Y + " 0 weatherinstruments:thermometer[facing=north]");
            shoot(context, world, "thermometer_front", 0.5, Y + 0.5, -0.75, 0.0F, 0.0F);
            shoot(context, world, "thermometer_angle", -0.6, Y + 1.6, -1.0, -45.0F, 40.0F);
            biome(world, "minecraft:snowy_plains");
            context.waitTicks(60);
            shoot(context, world, "thermometer_cold", 0.5, Y + 0.5, -0.75, 0.0F, 0.0F);
            biome(world, "minecraft:desert");
            context.waitTicks(60);
            shoot(context, world, "thermometer_hot", 0.5, Y + 0.5, -0.75, 0.0F, 0.0F);
            biome(world, "minecraft:plains");

            // Floor instruments stand on the grass in the middle of the scene.
            command(world, "setblock 0 " + Y + " 0 minecraft:air");
            command(world, "setblock 0 " + Y + " 1 minecraft:air");
            floorInstrument(context, world, "weather_vane");
            floorInstrument(context, world, "anemometer");
            // Close-up of the hub on the mast at 45 degrees (the mast once showed through the turning hub).
            command(world, "setblock 0 " + Y + " 0 weatherinstruments:anemometer");
            shoot(context, world, "anemometer_hub", 1.05, Y + 1.0, 1.05, 135.0F, 10.0F);
            command(world, "setblock 0 " + Y + " 0 minecraft:air");
            floorInstrument(context, world, "wind_sock");

            // Rain gauge with 0, 7 and 15 levels of water and with snow (set like a player would with /data).
            // The surface moves at 0.5 levels per second; with animations off it shows the level at once
            // (this also checks the animations = false option).
            context.runOnClient(client -> WIClientConfig.get().animations = false);
            command(world, "setblock 0 " + Y + " 0 weatherinstruments:rain_gauge[facing=south]");
            String gauge = "data merge block 0 " + Y + " 0 ";
            shoot(context, world, "rain_gauge_0", 0.5, Y + 0.6, 1.4, 180.0F, 15.0F);
            command(world, gauge + "{level:7,contents:\"water\"}");
            shoot(context, world, "rain_gauge_7", 0.5, Y + 0.6, 1.4, 180.0F, 15.0F);
            command(world, gauge + "{level:15,contents:\"water\"}");
            shoot(context, world, "rain_gauge_15", 0.5, Y + 0.6, 1.4, 180.0F, 15.0F);
            command(world, gauge + "{level:10,contents:\"snow\"}");
            shoot(context, world, "rain_gauge_snow", 0.5, Y + 0.6, 1.4, 180.0F, 15.0F);
            command(world, "setblock 0 " + Y + " 0 minecraft:air");
            context.runOnClient(client -> WIClientConfig.get().animations = true);

            // Storm glass: front and angle, then clear, rain and storm after 200 ticks (crystals have grown).
            floorInstrument(context, world, "storm_glass");
            command(world, "setblock 0 " + Y + " 0 weatherinstruments:storm_glass");
            for (String weather : new String[]{"clear", "rain", "thunder"}) {
                command(world, "weather " + weather);
                context.waitTicks(200);
                shoot(context, world, "storm_glass_" + (weather.equals("thunder") ? "storm" : weather), 0.5, Y + 0.6, 1.75, 180.0F, 8.0F);
            }
            command(world, "weather clear");
            command(world, "setblock 0 " + Y + " 0 minecraft:air");

            weatherStation(context, world);
            copperStages(context, world);
            tooltipLines(context, world);
            advancements(context, world);
            redstone(context, world);
            creativeTab(context, world);
            configScreen(context);
        }
        checkClientLog();
    }

    /**
     * The weather station of the concept board (5 x 3 blocks): all instruments together, in clear
     * weather and, after 200 ticks, in a thunderstorm. Same layout and camera direction as the
     * concept's station view (camera 4.6 / 3.3 / 5.6 blocks from the centre, looking at it).
     */
    private static void weatherStation(ClientGameTestContext context, TestSingleplayerContext world) {
        String[] blocks = {
                "-1 0 0 minecraft:oak_log", "0 0 -1 minecraft:oak_log", "1 0 0 minecraft:oak_planks",
                "-2 0 -1 weatherinstruments:anemometer", "0 1 -1 weatherinstruments:weather_vane",
                "2 0 -1 weatherinstruments:wind_sock", "-1 0 1 weatherinstruments:barometer[facing=south]",
                "-2 0 0 weatherinstruments:thermometer[facing=west]", "1 1 0 weatherinstruments:storm_glass",
                "2 0 1 weatherinstruments:rain_gauge[facing=south]"};
        for (String block : blocks) {
            String[] part = block.split(" ");
            command(world, "setblock " + part[0] + " " + (Y + Integer.parseInt(part[1])) + " " + part[2] + " " + part[3]);
        }
        command(world, "data merge block 2 " + Y + " 1 {level:7,contents:\"water\"}");
        // The concept camera has a 40 degree field of view, the game 70: move in by tan(20)/tan(35) ~ 0.52.
        double k = 0.52;
        double x = 0.5 + 4.6 * k, z = 0.5 + 5.6 * k, eye = Y + 0.45 + (3.3 - 0.45) * k;
        float yaw = (float) Math.toDegrees(Math.atan2(4.6, -5.6));      // looking towards -x, -z
        float pitch = (float) Math.toDegrees(Math.atan2(3.3 - 0.45, Math.hypot(4.6, 5.6)));
        context.waitTicks(60);
        shoot(context, world, "station_clear", x, eye, z, yaw, pitch);
        command(world, "weather thunder");
        context.waitTicks(200);
        shoot(context, world, "station_storm", x, eye, z, yaw, pitch);
        command(world, "weather clear");
    }

    /**
     * The lines tooltip mods show (SPEC.md 12.2), for every instrument of the weather station: not
     * empty and translated. Then the Jade tooltip of the barometer (Jade is loaded in this run).
     */
    private static void tooltipLines(ClientGameTestContext context, TestSingleplayerContext world) {
        int[][] instruments = {{-2, 0, -1}, {0, 1, -1}, {2, 0, -1}, {-1, 0, 1}, {-2, 0, 0}, {1, 1, 0}, {2, 0, 1}};
        for (int[] at : instruments) {
            BlockPos pos = new BlockPos(at[0], Y + at[1], at[2]);
            List<String> lines = context.computeOnClient(client -> InstrumentInfo.lines(client.level.getBlockEntity(pos))
                    .stream().map(Component::getString).toList());
            WeatherInstruments.LOGGER.info("Client game test: tooltip of {} -> {}", pos, lines);
            if (lines.isEmpty() || lines.stream().anyMatch(line -> line.isBlank() || line.contains(WeatherInstruments.MOD_ID + "."))) {
                throw new AssertionError("Tooltip lines of the instrument at " + pos + " are missing or untranslated: " + lines);
            }
        }
        // The barometer hangs on the south side of the log at (-1, 0, 0): stand on the ground in front
        // of it and look down at it with the HUD on, once the "game mode changed" chat line has faded.
        command(world, "gamemode creative @a");
        context.waitTicks(220);
        context.getInput().pressKey(InputConstants.KEY_F1);
        float pitch = (float) Math.toDegrees(Math.atan2(EYE - 0.5, 2.1));
        shoot(context, world, "jade_barometer", -0.5, Y + EYE, 3.1, 180.0F, pitch);
        context.getInput().pressKey(InputConstants.KEY_F1);
        command(world, "gamemode spectator @a");
    }

    /**
     * The mod's advancements (SPEC.md 9) are granted by playing, with the vanilla triggers: placing a
     * rain gauge under the open sky, waxing the station's barometer with a honeycomb, holding all
     * seven instruments. Then a screenshot of the mod's advancement tab.
     */
    private static void advancements(ClientGameTestContext context, TestSingleplayerContext world) {
        command(world, "gamemode creative @a");
        command(world, "clear @a");
        // A rain gauge on the grass south of the station, placed with the use key like a player does.
        BlockPos ground = new BlockPos(0, Y - 1, 4);
        command(world, "item replace entity @a weapon.mainhand with weatherinstruments:rain_gauge");
        command(world, String.format(Locale.ROOT, "tp @a 0.5 %d 6.5", Y));
        context.waitTicks(5);
        context.getInput().lookAt(ground);
        context.getInput().pressKey(options -> options.keyUse);
        context.waitTicks(5);
        assertAdvancement(world, "rain_catcher");
        // Honeycomb on the barometer of the station (south side of the log at (-1, 0, 0)).
        command(world, "item replace entity @a weapon.mainhand with minecraft:honeycomb");
        command(world, String.format(Locale.ROOT, "tp @a -0.5 %d 3.1", Y));
        context.waitTicks(5);
        context.getInput().lookAt(new BlockPos(-1, Y, 1));
        context.getInput().pressKey(options -> options.keyUse);
        context.waitTicks(5);
        assertAdvancement(world, "wax_on");
        assertAdvancement(world, "root");
        for (String item : List.of("barometer", "storm_glass", "weather_vane", "anemometer", "rain_gauge", "thermometer", "wind_sock")) {
            command(world, "give @a weatherinstruments:" + item);
        }
        context.waitTicks(5);
        assertAdvancement(world, "weather_station");

        context.setScreen(() -> {
            Minecraft client = Minecraft.getInstance();     // the supplier already runs on the client thread
            var advancements = client.player.connection.getAdvancements();
            advancements.setSelectedTab(advancements.get(WeatherInstruments.id("root")), false);
            return new AdvancementsScreen(advancements);
        });
        context.waitTicks(10);
        Path file = context.takeScreenshot("advancements");
        if (countMissingTexturePixels(file) > MAX_MISSING_TEXTURE_PIXELS) {
            throw new AssertionError("Screenshot advancements shows the missing texture: " + file);
        }
        context.setScreen(() -> null);
        command(world, "clear @a");
        command(world, "gamemode spectator @a");
    }

    /**
     * Redstone examples for the README (SPEC.md 6): a rain gauge at level 7 lights 7 blocks of dust
     * through a comparator; a barometer that sees rain a minute ahead lights a lamp through a
     * comparator behind its wall. Away from the station, east of it.
     */
    private static void redstone(ClientGameTestContext context, TestSingleplayerContext world) {
        // The barometer only forecasts while the weather cycle runs (the test turned it off).
        command(world, "gamerule minecraft:advance_weather true");
        command(world, "weather clear 60s");
        // Rain gauge -> comparator -> dust: the signal fades one level per block.
        command(world, "setblock 10 " + Y + " 0 weatherinstruments:rain_gauge[facing=south]");
        command(world, "data merge block 10 " + Y + " 0 {level:7,contents:\"water\"}");
        command(world, "setblock 10 " + Y + " 1 minecraft:comparator[facing=north]");
        command(world, "fill 10 " + Y + " 2 10 " + Y + " 9 minecraft:redstone_wire");
        command(world, "setblock 10 " + Y + " 10 minecraft:redstone_lamp");
        // Barometer on the south side of a wall; the comparator reads it through the wall from the north.
        command(world, "setblock 14 " + Y + " 0 minecraft:stone");
        command(world, "setblock 14 " + Y + " 1 weatherinstruments:barometer[facing=south]");
        command(world, "setblock 14 " + Y + " -1 minecraft:comparator[facing=south]");
        command(world, "fill 14 " + Y + " -2 14 " + Y + " -4 minecraft:redstone_wire");
        command(world, "setblock 14 " + Y + " -5 minecraft:redstone_lamp");
        context.waitTicks(60);
        shoot(context, world, "redstone_rain_gauge", 13.0, Y + 3.2, 5.0, 90.0F, 40.0F);
        shoot(context, world, "redstone_barometer", 18.0, Y + 3.5, -1.5, 90.0F, 35.0F);
        boolean lit = world.getServer().computeOnServer(server -> server.overworld()
                .getBlockState(new BlockPos(14, Y, -5)).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT));
        if (!lit) {
            throw new AssertionError("The barometer did not light the lamp with rain a minute ahead");
        }
        command(world, "gamerule minecraft:advance_weather false");
        command(world, "weather clear");
    }

    private static void assertAdvancement(TestSingleplayerContext world, String id) {
        boolean done = world.getServer().computeOnServer(server -> {
            AdvancementHolder advancement = server.getAdvancements().get(WeatherInstruments.id(id));
            if (advancement == null) {
                throw new AssertionError("Advancement " + id + " is not loaded");
            }
            return server.getPlayerList().getPlayers().getFirst().getAdvancements().getOrStartProgress(advancement).isDone();
        });
        if (!done) {
            throw new AssertionError("Advancement " + id + " was not granted");
        }
        WeatherInstruments.LOGGER.info("Client game test: advancement {} granted", id);
    }

    /** Opens the creative inventory on the mod's tab: checks its contents and takes a screenshot of the item icons. */
    private static void creativeTab(ClientGameTestContext context, TestSingleplayerContext world) {
        command(world, "gamemode creative @a");
        context.waitTicks(5);
        // Keeps the screen itself: the field holding the open screen is not the same in every version.
        CreativeModeInventoryScreen[] screen = new CreativeModeInventoryScreen[1];
        context.setScreen(() -> {
            Minecraft client = Minecraft.getInstance();     // the supplier already runs on the client thread
            return screen[0] = new CreativeModeInventoryScreen(client.player, client.player.connection.enabledFeatures(), false);
        });
        int shown = context.computeOnClient(client -> {
            CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(WeatherInstruments.id("instruments"));
            if (tab == null || !((FabricCreativeModeInventoryScreen) screen[0]).setSelectedTab(tab)) {
                throw new AssertionError("The mod's creative tab is missing");
            }
            // The items are only in the mod's tab, not in the vanilla "Functional Blocks".
            CreativeModeTab functional = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(
                    net.minecraft.resources.Identifier.withDefaultNamespace("functional_blocks"));
            if (functional != null && functional.getDisplayItems().stream()
                    .anyMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(WeatherInstruments.MOD_ID))) {
                throw new AssertionError("Mod items are listed in the Functional Blocks tab");
            }
            return tab.getDisplayItems().size();
        });
        if (shown != WIItems.creativeTabItems().size()) {
            throw new AssertionError("The creative tab shows " + shown + " items, expected " + WIItems.creativeTabItems().size());
        }
        context.waitTicks(10);
        Path file = context.takeScreenshot("creative_tab");
        if (countMissingTexturePixels(file) > MAX_MISSING_TEXTURE_PIXELS) {
            throw new AssertionError("Screenshot creative_tab shows the missing texture: " + file);
        }
        context.setScreen(() -> null);
        command(world, "gamemode spectator @a");
    }

    /** The client config screen (Mod Menu, NeoForge/Forge "Config"): shown, then closed with "Done", which saves. */
    private static void configScreen(ClientGameTestContext context) {
        ClientConfigScreen[] screen = new ClientConfigScreen[1];
        context.setScreen(() -> screen[0] = new ClientConfigScreen(null));
        context.waitTicks(10);
        Path file = context.takeScreenshot("config_screen");
        if (countMissingTexturePixels(file) > MAX_MISSING_TEXTURE_PIXELS) {
            throw new AssertionError("Screenshot config_screen shows the missing texture: " + file);
        }
        int distance = context.computeOnClient(client -> {
            screen[0].onClose();
            return WIClientConfig.get().animationDistance;
        });
        if (distance != 32) {
            throw new AssertionError("The config screen changed animationDistance to " + distance);
        }
        context.waitTicks(2);
        context.setScreen(() -> null);
    }

    /** Every copper instrument in its 4 copper stages side by side (east of the station), one shot each. */
    private static void copperStages(ClientGameTestContext context, TestSingleplayerContext world) {
        command(world, "weather clear");
        context.waitTicks(120);     // the rain of the previous scene fades out
        for (String instrument : List.of("barometer", "thermometer", "weather_vane", "anemometer", "rain_gauge", "storm_glass")) {
            boolean wall = instrument.equals("barometer") || instrument.equals("thermometer");
            String facing = wall || instrument.equals("rain_gauge") ? "[facing=south]" : "";
            for (int stage = 0; stage < STAGE_PREFIXES.length; stage++) {
                int x = 20 + 2 * stage;
                if (wall) {
                    command(world, "setblock " + x + " " + Y + " -1 minecraft:stone");
                }
                command(world, "setblock " + x + " " + Y + " 0 weatherinstruments:" + STAGE_PREFIXES[stage] + instrument + facing);
            }
            shoot(context, world, "stages_" + instrument, 23.5, Y + 1.4, 3.6, 180.0F, 12.0F);
            // Instruments first, then their walls (else they would break off and drop as items).
            command(world, "fill 20 " + Y + " 0 26 " + Y + " 0 minecraft:air");
            command(world, "fill 20 " + Y + " -1 26 " + Y + " -1 minecraft:air");
            command(world, "kill @e[type=minecraft:item]");
        }
    }

    /** A floor instrument at the scene centre: from the south (front) and at 45 degrees from above. */
    private static void floorInstrument(ClientGameTestContext context, TestSingleplayerContext world, String id) {
        command(world, "setblock 0 " + Y + " 0 weatherinstruments:" + id);
        shoot(context, world, id + "_front", 0.5, Y + 0.6, 2.0, 180.0F, 5.0F);
        shoot(context, world, id + "_angle", 1.7, Y + 1.8, 1.7, 135.0F, 35.0F);
        command(world, "setblock 0 " + Y + " 0 minecraft:air");
    }

    /** Changes the biome around the scene (the client gets the new biomes right away). */
    private static void biome(TestSingleplayerContext world, String biome) {
        command(world, "fillbiome -8 " + (Y - 4) + " -8 8 " + (Y + 8) + " 8 " + biome);
    }

    private static void command(TestSingleplayerContext world, String command) {
        world.getServer().runCommand(command);
    }

    /** Moves the player (eye position x, eyeY, z), waits for the scene to settle, takes a screenshot and checks it. */
    private static void shoot(ClientGameTestContext context, TestSingleplayerContext world, String name,
                              double x, double eyeY, double z, float yaw, float pitch) {
        command(world, String.format(Locale.ROOT, "tp @a %.3f %.3f %.3f %.1f %.1f", x, eyeY - EYE, z, yaw, pitch));
        context.waitTicks(30);
        Path file = context.takeScreenshot(name);
        int missing = countMissingTexturePixels(file);
        WeatherInstruments.LOGGER.info("Client game test: screenshot {} -> {} ({} missing-texture pixels)", name, file, missing);
        if (missing > MAX_MISSING_TEXTURE_PIXELS) {
            throw new AssertionError("Screenshot " + name + " shows the missing texture (" + missing + " pixels): " + file);
        }
    }

    /** Counts the magenta pixels (#F800F8) of Minecraft's missing texture. */
    static int countMissingTexturePixels(Path file) {
        BufferedImage image;
        try {
            image = ImageIO.read(file.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                if (r >= 240 && g <= 16 && b >= 240) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Fails if the client log reports missing models, textures or translations of the mod. */
    private static void checkClientLog() {
        Path log = Path.of("logs", "latest.log");
        List<String> problems = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(log, StandardCharsets.UTF_8)) {
                String lower = line.toLowerCase(Locale.ROOT);
                // Resource ids of the mod ("weatherinstruments:block/...") next to a problem word.
                if (lower.contains(WeatherInstruments.MOD_ID + ":") && (lower.contains("missing") || lower.contains("unable to")
                        || lower.contains("couldn't") || lower.contains("failed to load") || lower.contains("exception"))) {
                    problems.add(line);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read the client log " + log.toAbsolutePath(), e);
        }
        WeatherInstruments.LOGGER.info("Client game test: client log checked, {} problem lines", problems.size());
        if (!problems.isEmpty()) {
            throw new AssertionError("The client log reports problems with the mod:\n" + String.join("\n", problems));
        }
    }
}
