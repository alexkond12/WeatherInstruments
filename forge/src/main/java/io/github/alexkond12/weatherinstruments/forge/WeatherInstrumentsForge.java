package io.github.alexkond12.weatherinstruments.forge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.command.ForecastCommand;
import io.github.alexkond12.weatherinstruments.item.WIItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Minecraft Forge entry point: registers the mod's content and hooks up the events the
 * shared code needs. All gameplay logic lives in the common project.
 */
@Mod(WeatherInstruments.MOD_ID)
public final class WeatherInstrumentsForge {
    public WeatherInstrumentsForge(FMLJavaModLoadingContext context) {
        WeatherInstruments.init("Forge", FMLPaths.CONFIGDIR.get());
        ForgeRegistrySink sink = new ForgeRegistrySink();
        WeatherInstruments.registerContent(sink);
        sink.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(WeatherInstrumentsForge::addToCreativeTab);
        RegisterCommandsEvent.BUS.addListener(event -> ForecastCommand.register(event.getDispatcher()));
        if (FMLEnvironment.dist == Dist.CLIENT) {
            WeatherInstrumentsForgeClient.init();
        }
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            WIItems.creativeTabItems().forEach(event::accept);
        }
    }
}
