package io.github.alexkond12.weatherinstruments.forge;

import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import io.github.alexkond12.weatherinstruments.client.render.BarometerRenderer;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge client setup: client config and block entity renderers. Only loaded on the client. */
final class WeatherInstrumentsForgeClient {
    private WeatherInstrumentsForgeClient() {
    }

    static void init() {
        WIClientConfig.load(FMLPaths.CONFIGDIR.get());
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(event ->
                event.registerBlockEntityRenderer(WIBlockEntities.BAROMETER.get(), BarometerRenderer::new));
    }
}
