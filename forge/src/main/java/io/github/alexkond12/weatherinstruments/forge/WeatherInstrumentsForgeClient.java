package io.github.alexkond12.weatherinstruments.forge;

import io.github.alexkond12.weatherinstruments.client.render.WIRenderers;
import io.github.alexkond12.weatherinstruments.client.screen.ClientConfigScreen;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge client setup: client config (with its screen behind the mod list's "Config" button) and block entity renderers. Only loaded on the client. */
final class WeatherInstrumentsForgeClient {
    private WeatherInstrumentsForgeClient() {
    }

    static void init(FMLJavaModLoadingContext context) {
        WIClientConfig.load(FMLPaths.CONFIGDIR.get());
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ClientConfigScreen(parent)));
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(event ->
                WIRenderers.registerAll(event::registerBlockEntityRenderer));
    }
}
