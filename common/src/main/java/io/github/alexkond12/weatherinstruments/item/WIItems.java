package io.github.alexkond12.weatherinstruments.item;

import io.github.alexkond12.weatherinstruments.block.CopperAging;
import io.github.alexkond12.weatherinstruments.block.CopperFamily;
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
import java.util.function.IntFunction;
import java.util.function.Supplier;

/** The mod's items: one block item per block, in creative tab order (grouped by instrument). */
public final class WIItems {
    private static final List<Supplier<? extends Item>> CREATIVE_ORDER = new ArrayList<>();

    private WIItems() {
    }

    /** Items for the creative tab, in display order. */
    public static List<Item> creativeTabItems() {
        return CREATIVE_ORDER.stream().<Item>map(Supplier::get).toList();
    }

    public static void registerAll(RegistrySink sink) {
        // Grouped by instrument; each copper instrument shows its 4 stages, then the waxed ones.
        family(sink, WIBlocks.BAROMETERS, stage -> List.of(Component.translatable(LangKeys.TOOLTIP_BAROMETER),
                Component.translatable(LangKeys.TOOLTIP_BAROMETER_RANGE, minutes(WIConfig.get().barometerHorizon(stage)))));
        family(sink, WIBlocks.THERMOMETERS, stage -> oneLine("thermometer"));
        family(sink, WIBlocks.WEATHER_VANES, stage -> oneLine("weather_vane"));
        family(sink, WIBlocks.ANEMOMETERS, stage -> oneLine("anemometer"));
        instrument(sink, "wind_sock", WIBlocks.WIND_SOCK);
        family(sink, WIBlocks.RAIN_GAUGES, stage -> oneLine("rain_gauge"));
        family(sink, WIBlocks.STORM_GLASSES, stage -> List.of(Component.translatable(LangKeys.tooltip("storm_glass")),
                Component.translatable(LangKeys.TOOLTIP_BAROMETER_RANGE, minutes(WIConfig.get().stormGlassHorizon(stage)))));

        // All items are only in the mod's own tab (the author's choice; SPEC.md 5.0 left it open).
        sink.creativeTab("instruments", builder -> builder
                .title(Component.translatable(LangKeys.CREATIVE_TAB))
                .icon(() -> new ItemStack(CREATIVE_ORDER.getFirst().get())), WIItems::creativeTabItems);
    }

    /** The 8 items of a copper instrument; the tooltip is computed when shown (the config may change). */
    private static void family(RegistrySink sink, CopperFamily family, IntFunction<List<Component>> tooltip) {
        for (int waxed = 0; waxed < 2; waxed++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                int s = stage;
                boolean w = waxed == 1;
                CREATIVE_ORDER.add(sink.item(family.id(s, w),
                        p -> new InstrumentBlockItem(family.block(s, w), p, () -> tooltip.apply(s)),
                        () -> new Item.Properties().useBlockDescriptionPrefix()));
            }
        }
    }

    private static List<Component> oneLine(String instrument) {
        return List.of(Component.translatable(LangKeys.tooltip(instrument)));
    }

    /** A forecast horizon in whole minutes, at least 1. */
    private static int minutes(int ticks) {
        return Math.max(1, Math.round(ticks / 1200.0F));
    }

    /** A block item with the one-line tooltip {@code tooltip.weatherinstruments.<id>}. */
    private static void instrument(RegistrySink sink, String id, Supplier<? extends Block> block) {
        CREATIVE_ORDER.add(sink.item(id,
                p -> new InstrumentBlockItem(block.get(), p, () -> List.of(Component.translatable(LangKeys.tooltip(id)))),
                () -> new Item.Properties().useBlockDescriptionPrefix()));
    }
}
