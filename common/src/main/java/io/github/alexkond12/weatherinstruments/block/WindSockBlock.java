package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.block.entity.InstrumentBlockEntity;
import io.github.alexkond12.weatherinstruments.block.entity.WIBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Wind sock (SPEC.md 5.7): a striped sleeve on a pole, stretched out by the wind. */
public class WindSockBlock extends FloorInstrumentBlock {
    private static final double[] OUTLINE = {6, 0, 6, 10, 16, 10};
    private static final double[] COLLISION = {6.5, 0, 6.5, 9.5, 16, 9.5};

    public WindSockBlock(Properties properties) {
        super(properties, OUTLINE, COLLISION, null);
    }

    @Override
    protected BlockEntityType<? extends InstrumentBlockEntity> blockEntityType() {
        return WIBlockEntities.WIND_SOCK.get();
    }
}
