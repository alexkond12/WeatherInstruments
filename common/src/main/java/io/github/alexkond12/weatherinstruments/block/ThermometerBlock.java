package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Thermometer (SPEC.md 5.6): hangs on a wall, the red column shows the local temperature. */
public class ThermometerBlock extends WallInstrumentBlock {
    /** Outline in pixels, facing south (back on z = 0). */
    private static final double[] BOX = {4.5, 0.5, 0, 11.5, 16, 2.3};

    public ThermometerBlock(Copper copper, Properties properties) {
        super(properties, BOX, copper);
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.THERMOMETER.get();
    }

    /** A plain thermometer that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends ThermometerBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
