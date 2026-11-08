package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Weather vane (SPEC.md 5.3): the arrow turns into the wind; the compass cross below it always points
 * to the real north (so the block has no facing).
 */
public class WeatherVaneBlock extends FloorInstrumentBlock {
    private static final double[] OUTLINE = {2, 0, 2, 14, 16, 14};
    private static final double[] COLLISION = {6, 0, 6, 10, 16, 10};

    public WeatherVaneBlock(Copper copper, Properties properties) {
        super(properties, OUTLINE, COLLISION, copper);
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.WEATHER_VANE.get();
    }

    /** A plain weather vane that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends WeatherVaneBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
