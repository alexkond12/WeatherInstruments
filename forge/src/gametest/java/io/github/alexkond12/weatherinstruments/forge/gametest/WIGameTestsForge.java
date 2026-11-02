package io.github.alexkond12.weatherinstruments.forge.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.gametest.WIGameTests;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/**
 * A small extra mod that only exists in Forge game test runs (src/gametest): Forge loads a folder
 * as mod code only if it has its own mods.toml, so the game test classes form their own mod.
 * It registers the shared game test functions; the tests themselves are data in its resources.
 */
@Mod(WIGameTestsForge.MOD_ID)
public final class WIGameTestsForge {
    public static final String MOD_ID = "weatherinstruments_gametest";

    public WIGameTestsForge(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(event ->
                event.register(Registries.TEST_FUNCTION, helper ->
                        WIGameTests.registerAll((name, function) -> helper.register(WeatherInstruments.id(name), function))));
    }
}
