package io.github.alexkond12.weatherinstruments.fabric;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import io.github.alexkond12.weatherinstruments.item.WIItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.CreativeModeTabs;

/**
 * Fabric entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
public final class WeatherInstrumentsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WeatherInstruments.init("Fabric", FabricLoader.getInstance().getConfigDir());
        WeatherInstruments.registerContent(new FabricRegistrySink());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> WIItems.creativeTabItems().forEach(output::accept));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ForecastCommand.register(dispatcher));
    }
}
