package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Anemometer (SPEC.md 5.4): three copper cups spin faster in stronger wind. */
public class AnemometerBlock extends FloorInstrumentBlock {
    private static final double[] OUTLINE = {1, 0, 1, 15, 16, 15};
    private static final double[] COLLISION = {6, 0, 6, 10, 15, 10};

    public AnemometerBlock(Copper copper, Properties properties) {
        super(properties, OUTLINE, COLLISION, copper);
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.ANEMOMETER.get();
    }

    /** A plain anemometer that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends AnemometerBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
