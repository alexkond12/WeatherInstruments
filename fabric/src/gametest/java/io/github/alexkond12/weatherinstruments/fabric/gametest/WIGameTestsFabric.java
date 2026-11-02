package io.github.alexkond12.weatherinstruments.fabric.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.gametest.WIGameTests;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Entry point of the small extra mod that only exists in Fabric game test runs (src/gametest).
 * It registers the shared game test functions; the tests themselves are data in its resources.
 */
public final class WIGameTestsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WIGameTests.registerAll((name, function) ->
                Registry.register(BuiltInRegistries.TEST_FUNCTION, WeatherInstruments.id(name), function));
    }
}
