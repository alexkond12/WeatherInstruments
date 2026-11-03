package io.github.alexkond12.weatherinstruments.fabric;

import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import io.github.alexkond12.weatherinstruments.client.render.BarometerRenderer;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric client entry point: client config and block entity renderers. */
public final class WeatherInstrumentsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WIClientConfig.load(FabricLoader.getInstance().getConfigDir());
        BlockEntityRendererRegistry.register(WIBlockEntities.BAROMETER.get(), BarometerRenderer::new);
    }
}
