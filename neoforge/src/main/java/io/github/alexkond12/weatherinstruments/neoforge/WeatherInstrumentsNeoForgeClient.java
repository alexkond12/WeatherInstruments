package io.github.alexkond12.weatherinstruments.neoforge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.client.screen.ClientConfigScreen;
import io.github.alexkond12.weatherinstruments.client.render.WIRenderers;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** NeoForge client entry point: client config (with its screen behind the mod list's "Config" button) and block entity renderers. */
@Mod(value = WeatherInstruments.MOD_ID, dist = Dist.CLIENT)
public final class WeatherInstrumentsNeoForgeClient {
    public WeatherInstrumentsNeoForgeClient(IEventBus modBus, ModContainer container) {
        WIClientConfig.load(FMLPaths.CONFIGDIR.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ClientConfigScreen(parent));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                WIRenderers.registerAll(event::registerBlockEntityRenderer));
    }
}
