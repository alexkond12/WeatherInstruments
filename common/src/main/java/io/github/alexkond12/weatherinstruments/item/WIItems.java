package io.github.alexkond12.weatherinstruments.item;

import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.WIBlocks;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The mod's items: one block item per block, in creative tab order. */
public final class WIItems {
    private static final List<Supplier<? extends Item>> CREATIVE_ORDER = new ArrayList<>();

    private WIItems() {
    }

    /** Items for the creative tab, in display order (the barometers by stage, unwaxed first). */
    public static List<Item> creativeTabItems() {
        return CREATIVE_ORDER.stream().<Item>map(Supplier::get).toList();
    }

    public static void registerAll(RegistrySink sink) {
        for (int waxed = 0; waxed < 2; waxed++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                int s = stage;
                boolean w = waxed == 1;
                CREATIVE_ORDER.add(sink.item(CopperAging.barometerId(s, w),
                        p -> new InstrumentBlockItem(WIBlocks.barometer(s, w), p, () -> barometerTooltip(s)),
                        () -> new Item.Properties().useBlockDescriptionPrefix()));
            }
        }
        instrument(sink, "thermometer", WIBlocks.THERMOMETER);
        instrument(sink, "weather_vane", WIBlocks.WEATHER_VANE);
        instrument(sink, "anemometer", WIBlocks.ANEMOMETER);
        instrument(sink, "wind_sock", WIBlocks.WIND_SOCK);
        instrument(sink, "rain_gauge", WIBlocks.RAIN_GAUGE);
        instrument(sink, "storm_glass", WIBlocks.STORM_GLASS);

        // The mod's own tab; the items are also listed in the vanilla "Functional Blocks" tab (SPEC.md 5.0).
        sink.creativeTab("instruments", builder -> builder
                .title(Component.translatable(LangKeys.CREATIVE_TAB))
                .icon(() -> new ItemStack(CREATIVE_ORDER.getFirst().get())), WIItems::creativeTabItems);
    }

    /** A block item with the one-line tooltip {@code tooltip.weatherinstruments.<id>}. */
    private static void instrument(RegistrySink sink, String id, Supplier<? extends Block> block) {
        CREATIVE_ORDER.add(sink.item(id,
                p -> new InstrumentBlockItem(block.get(), p, () -> List.of(Component.translatable(LangKeys.tooltip(id)))),
                () -> new Item.Properties().useBlockDescriptionPrefix()));
    }

    /** "Shows upcoming weather changes" and "Sees N minutes ahead" for the stage's horizon. */
    private static List<Component> barometerTooltip(int stage) {
        int minutes = Math.max(1, Math.round(WIConfig.get().barometerHorizon(stage) / 1200.0F));
        return List.of(Component.translatable(LangKeys.TOOLTIP_BAROMETER),
                Component.translatable(LangKeys.TOOLTIP_BAROMETER_RANGE, minutes));
    }
}
