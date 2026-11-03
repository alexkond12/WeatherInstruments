package io.github.alexkond12.weatherinstruments.client.render;

import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Every block entity renderer of the mod; each loader registers them through its own API. */
public final class WIRenderers {
    /** A loader's way of registering a block entity renderer. */
    public interface Registrar {
        <T extends BlockEntity, S extends BlockEntityRenderState> void register(BlockEntityType<? extends T> type,
                                                                              BlockEntityRendererProvider<T, S> provider);
    }

    private WIRenderers() {
    }

    public static void registerAll(Registrar registrar) {
        registrar.register(WIBlockEntities.BAROMETER.get(), BarometerRenderer::new);
        registrar.register(WIBlockEntities.THERMOMETER.get(), ThermometerRenderer::new);
        registrar.register(WIBlockEntities.WEATHER_VANE.get(), WeatherVaneRenderer::new);
        registrar.register(WIBlockEntities.ANEMOMETER.get(), AnemometerRenderer::new);
        registrar.register(WIBlockEntities.WIND_SOCK.get(), WindSockRenderer::new);
        registrar.register(WIBlockEntities.RAIN_GAUGE.get(), RainGaugeRenderer::new);
        registrar.register(WIBlockEntities.STORM_GLASS.get(), StormGlassRenderer::new);
    }
}
