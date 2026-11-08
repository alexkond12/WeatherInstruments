package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Storm glass (SPEC.md 5.2): a decorative forecaster. The crystals inside show the coming weather; its
 * copper lid and belt age like the barometer and shorten the horizon the same way (the author's
 * choice, the spec had a fixed horizon). The comparator says which weather: clear 0, rain 8, storm 15.
 */
public class StormGlassBlock extends FloorInstrumentBlock {
    private static final double[] OUTLINE = {3.6, 0, 3.6, 12.4, 16, 12.4};

    public StormGlassBlock(Copper copper, Properties properties) {
        super(properties, OUTLINE, OUTLINE, copper);
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.STORM_GLASS.get();
    }

    /** A plain storm glass that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends StormGlassBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
