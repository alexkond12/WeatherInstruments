package io.github.alexkond12.weatherinstruments.neoforge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import io.github.alexkond12.weatherinstruments.item.WIItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * NeoForge entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
@Mod(WeatherInstruments.MOD_ID)
public final class WeatherInstrumentsNeoForge {
    public WeatherInstrumentsNeoForge(IEventBus modBus) {
        WeatherInstruments.init("NeoForge", FMLPaths.CONFIGDIR.get());
        NeoForgeRegistrySink sink = new NeoForgeRegistrySink();
        WeatherInstruments.registerContent(sink);
        sink.register(modBus);
        modBus.addListener(WeatherInstrumentsNeoForge::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ForecastCommand.register(event.getDispatcher()));
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            WIItems.creativeTabItems().forEach(event::accept);
        }
    }
}
