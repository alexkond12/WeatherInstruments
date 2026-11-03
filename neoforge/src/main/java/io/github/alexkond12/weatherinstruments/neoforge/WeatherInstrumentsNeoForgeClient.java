package io.github.alexkond12.weatherinstruments.neoforge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import io.github.alexkond12.weatherinstruments.client.render.BarometerRenderer;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** NeoForge client entry point: client config and block entity renderers. */
@Mod(value = WeatherInstruments.MOD_ID, dist = Dist.CLIENT)
public final class WeatherInstrumentsNeoForgeClient {
    public WeatherInstrumentsNeoForgeClient(IEventBus modBus) {
        WIClientConfig.load(FMLPaths.CONFIGDIR.get());
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(WIBlockEntities.BAROMETER.get(), BarometerRenderer::new));
    }
}
