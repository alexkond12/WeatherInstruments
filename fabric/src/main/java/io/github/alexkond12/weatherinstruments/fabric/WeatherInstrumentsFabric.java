package io.github.alexkond12.weatherinstruments.fabric;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import net.fabricmc.api.ModInitializer;

/**
 * Fabric entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
public final class WeatherInstrumentsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WeatherInstruments.init("Fabric");
    }
}
