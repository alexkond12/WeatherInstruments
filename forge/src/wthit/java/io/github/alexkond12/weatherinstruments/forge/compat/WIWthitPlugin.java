package io.github.alexkond12.weatherinstruments.forge.compat;

import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import io.github.alexkond12.weatherinstruments.compat.InstrumentInfo;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * WTHIT plugin for Forge (SPEC.md 12.2; Jade has no Forge build for 26.x), declared in
 * waila_plugins.json and only loaded when WTHIT is installed. Same lines as the Jade plugin.
 */
public class WIWthitPlugin implements IWailaClientPlugin {
    @Override
    public void register(IClientRegistrar registrar) {
        registrar.body(Provider.INSTANCE, InstrumentBlock.class);
    }

    private enum Provider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            BlockEntity blockEntity = accessor.getBlockEntity();
            if (blockEntity != null) {
                InstrumentInfo.lines(blockEntity).forEach(tooltip::addLine);
            }
        }
    }
}
