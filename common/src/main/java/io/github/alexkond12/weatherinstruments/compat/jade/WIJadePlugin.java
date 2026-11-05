package io.github.alexkond12.weatherinstruments.compat.jade;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import io.github.alexkond12.weatherinstruments.compat.InstrumentInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade plugin (SPEC.md 12.2), only loaded when Jade is installed: NeoForge finds it by the
 * annotation, Fabric by the {@code jade} entry point in fabric.mod.json. The lines come from
 * {@link InstrumentInfo}; Jade shows them under the block name.
 */
@WailaPlugin(WeatherInstruments.MOD_ID)
public class WIJadePlugin implements IWailaPlugin {
    /** Also the key of the plugin's switch in Jade's settings. */
    public static final Identifier UID = WeatherInstruments.id("instruments");

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Provider.INSTANCE, InstrumentBlock.class);
    }

    private enum Provider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            BlockEntity blockEntity = accessor.getBlockEntity();
            if (blockEntity != null) {
                InstrumentInfo.lines(blockEntity).forEach(tooltip::add);
            }
        }

        @Override
        public Identifier getUid() {
            return UID;
        }
    }
}
