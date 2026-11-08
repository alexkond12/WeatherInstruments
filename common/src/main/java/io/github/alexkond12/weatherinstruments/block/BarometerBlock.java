package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Barometer (SPEC.md 5.1): hangs on a wall like a wall torch, shows the coming weather with a needle
 * and outputs it to comparators. There are 8 blocks: 4 copper stages, each plain and waxed; the
 * stage sets how far ahead it sees. Waxing, scraping and aging: {@link InstrumentBlock}.
 *
 * <p>{@link #FACING} is the side the dial faces; the wall is behind it.</p>
 */
public class BarometerBlock extends WallInstrumentBlock {
    /** Outline in pixels, facing south (back on z = 0): the octagonal body is 12x12, with glass 3.35 deep. */
    private static final double[] BOX = {2, 2, 0, 14, 14, 3.4};

    public BarometerBlock(Copper copper, Properties properties) {
        super(properties, BOX, copper);
    }

    /** Copper stage, 0 = unaffected .. 3 = oxidized. */
    public int stage() {
        return copperStage();
    }

    public boolean waxed() {
        return copper() != null && copper().waxed();
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.BAROMETER.get();
    }

    /** A plain barometer that ages like vanilla copper (see {@link WeatheringInstrument}). */
    public static class Weathering extends BarometerBlock implements WeatheringInstrument {
        public Weathering(Copper copper, Properties properties) {
            super(copper, properties);
        }
    }
}
