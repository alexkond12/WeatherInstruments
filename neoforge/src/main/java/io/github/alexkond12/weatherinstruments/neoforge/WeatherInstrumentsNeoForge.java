package io.github.alexkond12.weatherinstruments.neoforge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
@Mod(WeatherInstruments.MOD_ID)
public final class WeatherInstrumentsNeoForge {
    public WeatherInstrumentsNeoForge(IEventBus modBus) {
        WeatherInstruments.init("NeoForge");
    }
}
