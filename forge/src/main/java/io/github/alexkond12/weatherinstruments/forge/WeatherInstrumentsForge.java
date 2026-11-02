package io.github.alexkond12.weatherinstruments.forge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Minecraft Forge entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
@Mod(WeatherInstruments.MOD_ID)
public final class WeatherInstrumentsForge {
    public WeatherInstrumentsForge(FMLJavaModLoadingContext context) {
        WeatherInstruments.init("Forge");
    }
}
