package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/** The mod's blocks: factories and registration order, without loader code (SPEC.md 3.4). */
public final class WIBlocks {
    /** Map colours of the vanilla copper stages. */
    private static final MapColor[] COPPER_COLORS = {
            MapColor.COLOR_ORANGE, MapColor.TERRACOTTA_LIGHT_GRAY, MapColor.WARPED_STEM, MapColor.WARPED_NYLIUM};

    /** Every copper instrument has 8 blocks (4 stages, plain and waxed); the wind sock is not copper. */
    public static final CopperFamily BAROMETERS = new CopperFamily("barometer");
    public static final CopperFamily THERMOMETERS = new CopperFamily("thermometer");
    public static final CopperFamily WEATHER_VANES = new CopperFamily("weather_vane");
    public static final CopperFamily ANEMOMETERS = new CopperFamily("anemometer");
    public static final CopperFamily RAIN_GAUGES = new CopperFamily("rain_gauge");
    public static final CopperFamily STORM_GLASSES = new CopperFamily("storm_glass");
    /** In creative tab order. */
    public static final List<CopperFamily> FAMILIES = List.of(BAROMETERS, THERMOMETERS, WEATHER_VANES, ANEMOMETERS, RAIN_GAUGES, STORM_GLASSES);

    private static final List<Supplier<? extends Block>> ALL = new ArrayList<>();
    /** The plain, unaffected block of each instrument (its original id). */
    public static Supplier<ThermometerBlock> THERMOMETER;
    public static Supplier<WeatherVaneBlock> WEATHER_VANE;
    public static Supplier<AnemometerBlock> ANEMOMETER;
    public static Supplier<WindSockBlock> WIND_SOCK;
    public static Supplier<RainGaugeBlock> RAIN_GAUGE;
    public static Supplier<StormGlassBlock> STORM_GLASS;

    private WIBlocks() {
    }

    public static BarometerBlock barometer(int stage, boolean waxed) {
        return (BarometerBlock) BAROMETERS.block(stage, waxed);
    }

    /** All 8 barometer blocks: unwaxed stages 0..3, then waxed stages 0..3. */
    public static List<Block> barometers() {
        return BAROMETERS.blocks();
    }

    /** Every block of the mod, in registration order. */
    public static List<Block> all() {
        return ALL.stream().<Block>map(Supplier::get).toList();
    }

    public static void registerAll(RegistrySink sink) {
        family(sink, BAROMETERS, BarometerBlock::new, BarometerBlock.Weathering::new, WIBlocks::copper);
        THERMOMETER = family(sink, THERMOMETERS, ThermometerBlock::new, ThermometerBlock.Weathering::new, WIBlocks::copper);
        WEATHER_VANE = family(sink, WEATHER_VANES, WeatherVaneBlock::new, WeatherVaneBlock.Weathering::new, WIBlocks::copper);
        ANEMOMETER = family(sink, ANEMOMETERS, AnemometerBlock::new, AnemometerBlock.Weathering::new, WIBlocks::copper);
        WIND_SOCK = add(sink.block("wind_sock", WindSockBlock::new, () -> copper(0)));
        RAIN_GAUGE = family(sink, RAIN_GAUGES, RainGaugeBlock::new, RainGaugeBlock.Weathering::new, WIBlocks::copper);
        // SPEC.md 5.0: glass sound, strength 0.8, any tool, always drops; the map colour follows its copper.
        STORM_GLASS = family(sink, STORM_GLASSES, StormGlassBlock::new, StormGlassBlock.Weathering::new, stage -> BlockBehaviour.Properties.of()
                .mapColor(COPPER_COLORS[stage]).strength(0.8F).sound(SoundType.GLASS).noOcclusion());
    }

    /**
     * Registers the 8 blocks of a copper instrument (plain ones age, so they tick randomly) and returns
     * the plain stage-0 block.
     */
    @SuppressWarnings("unchecked")
    private static <B extends InstrumentBlock> Supplier<B> family(RegistrySink sink, CopperFamily family,
                                                                   BiFunction<InstrumentBlock.Copper, BlockBehaviour.Properties, ? extends B> waxed,
                                                                   BiFunction<InstrumentBlock.Copper, BlockBehaviour.Properties, ? extends B> weathering,
                                                                   IntFunction<BlockBehaviour.Properties> properties) {
        Supplier<B> first = null;
        for (int w = 0; w < 2; w++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                int s = stage;
                boolean isWaxed = w == 1;
                InstrumentBlock.Copper copper = new InstrumentBlock.Copper(family, s, isWaxed);
                Supplier<B> block = (Supplier<B>) (isWaxed
                        ? sink.block(family.id(s, true), p -> waxed.apply(copper, p), () -> properties.apply(s))
                        : sink.block(family.id(s, false), p -> weathering.apply(copper, p), () -> properties.apply(s).randomTicks()));
                family.set(s, isWaxed, block);
                add(block);
                if (first == null) {
                    first = block;
                }
            }
        }
        return first;
    }

    private static <B extends Block> Supplier<B> add(Supplier<B> block) {
        ALL.add(block);
        return block;
    }

    /** SPEC.md 5.0: copper sound, strength 3.0 / 6.0, needs a stone pickaxe, not a full block. */
    private static BlockBehaviour.Properties copper(int stage) {
        return BlockBehaviour.Properties.of()
                .mapColor(COPPER_COLORS[stage])
                .strength(3.0F, 6.0F)
                .sound(SoundType.COPPER)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }
}
