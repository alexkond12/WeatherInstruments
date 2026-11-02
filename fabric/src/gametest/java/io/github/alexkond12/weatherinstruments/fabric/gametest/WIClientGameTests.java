package io.github.alexkond12.weatherinstruments.fabric.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/**
 * Client game test with screenshots (SPEC.md 14.4): starts a real client, builds a scene with
 * commands and checks the screenshots for missing textures. Only uses the parts of the Fabric
 * client game test API that are the same on 26.1.2, 26.2 and 26.3.
 */
public final class WIClientGameTests implements FabricClientGameTest {
    /** Superflat surface: the first air block above the grass. */
    private static final int SURFACE_Y = -60;
    /** Pixels of the "missing texture" magenta tolerated before the test fails (none expected). */
    private static final int MAX_MISSING_TEXTURE_PIXELS = 0;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            // F1 like a player: hiding the HUD works differently in 26.1 and 26.2+, the key does not
            // (its code differs too, which is why it comes from the InputConstants of each version).
            context.getInput().pressKey(InputConstants.KEY_F1);
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("weather clear");
            world.getServer().runCommand("gamerule minecraft:advance_time false");
            world.getServer().runCommand("gamerule minecraft:advance_weather false");

            // Pilot scene until the instruments exist: a vanilla copper block in front of the camera.
            world.getServer().runCommand("setblock 0 " + SURFACE_Y + " 0 minecraft:copper_block");
            shoot(context, world, "smoke_copper_block", 0.5, SURFACE_Y + 0.2, -2.5, 0.0F, 20.0F);
        }
    }

    /** Moves the player, waits for the scene to settle, takes a screenshot and checks it. */
    private static void shoot(ClientGameTestContext context, TestSingleplayerContext world, String name,
                              double x, double y, double z, float yaw, float pitch) {
        world.getServer().runCommand("gamemode spectator @a");
        world.getServer().runCommand(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch));
        context.waitTicks(40);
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
}
