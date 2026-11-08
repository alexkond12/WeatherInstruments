package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;
import java.util.function.Supplier;

/** Block entity types of the mod; created by the loaders through {@link RegistrySink}. */
public final class WIBlockEntities {
    public static Supplier<BlockEntityType<BarometerBlockEntity>> BAROMETER;
    public static Supplier<BlockEntityType<ThermometerBlockEntity>> THERMOMETER;
    public static Supplier<BlockEntityType<WeatherVaneBlockEntity>> WEATHER_VANE;
    public static Supplier<BlockEntityType<AnemometerBlockEntity>> ANEMOMETER;
    public static Supplier<BlockEntityType<WindSockBlockEntity>> WIND_SOCK;
    public static Supplier<BlockEntityType<RainGaugeBlockEntity>> RAIN_GAUGE;
    public static Supplier<BlockEntityType<StormGlassBlockEntity>> STORM_GLASS;

    private WIBlockEntities() {
    }

    public static void registerAll(RegistrySink sink) {
        BAROMETER = sink.blockEntity("barometer", BarometerBlockEntity::new, WIBlocks.BAROMETERS::blocks);
        THERMOMETER = sink.blockEntity("thermometer", ThermometerBlockEntity::new, WIBlocks.THERMOMETERS::blocks);
        WEATHER_VANE = sink.blockEntity("weather_vane", WeatherVaneBlockEntity::new, WIBlocks.WEATHER_VANES::blocks);
        ANEMOMETER = sink.blockEntity("anemometer", AnemometerBlockEntity::new, WIBlocks.ANEMOMETERS::blocks);
        WIND_SOCK = sink.blockEntity("wind_sock", WindSockBlockEntity::new, () -> List.of(WIBlocks.WIND_SOCK.get()));
        RAIN_GAUGE = sink.blockEntity("rain_gauge", RainGaugeBlockEntity::new, WIBlocks.RAIN_GAUGES::blocks);
        STORM_GLASS = sink.blockEntity("storm_glass", StormGlassBlockEntity::new, WIBlocks.STORM_GLASSES::blocks);
    }
}
