package io.github.alexkond12.weatherinstruments.neoforge.gametest;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.gametest.WIGameTests;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

/**
 * A small extra mod that only exists in NeoForge game test runs (src/gametest). It registers the
 * shared game test functions; the tests themselves are data in its resources.
 */
@Mod(WIGameTestsNeoForge.MOD_ID)
public final class WIGameTestsNeoForge {
    public static final String MOD_ID = "weatherinstruments_gametest";

    public WIGameTestsNeoForge(IEventBus modBus) {
        // Registered under the main mod's namespace, which the test data refers to.
        DeferredRegister<Consumer<GameTestHelper>> functions =
                DeferredRegister.create(Registries.TEST_FUNCTION, WeatherInstruments.MOD_ID);
        WIGameTests.registerAll((name, function) -> functions.register(name, () -> function));
        functions.register(modBus);
    }
}
