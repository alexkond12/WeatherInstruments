package io.github.alexkond12.weatherinstruments.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Block item of an instrument with grey tooltip lines saying what it does (SPEC.md 5.0). */
public class InstrumentBlockItem extends BlockItem {
    private final Supplier<List<Component>> tooltip;

    public InstrumentBlockItem(Block block, Properties properties, Supplier<List<Component>> tooltip) {
        super(block, properties);
        this.tooltip = tooltip;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        for (Component line : tooltip.get()) {
            builder.accept(line.copy().withStyle(ChatFormatting.GRAY));
        }
    }
}
