package io.github.alexkond12.weatherinstruments.fabric;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
public final class WeatherInstrumentsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WeatherInstruments.init("Fabric", FabricLoader.getInstance().getConfigDir());
        WeatherInstruments.registerContent(new FabricRegistrySink());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ForecastCommand.register(dispatcher));
    }
}
