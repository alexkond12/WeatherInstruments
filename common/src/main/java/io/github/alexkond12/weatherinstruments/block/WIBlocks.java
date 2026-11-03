package io.github.alexkond12.weatherinstruments.block;

import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The mod's blocks: factories and registration order, without loader code (SPEC.md 3.4). */
public final class WIBlocks {
    /** Map colours of the vanilla copper stages. */
    private static final MapColor[] COPPER_COLORS = {
            MapColor.COLOR_ORANGE, MapColor.TERRACOTTA_LIGHT_GRAY, MapColor.WARPED_STEM, MapColor.WARPED_NYLIUM};

    /** [stage][waxed ? 1 : 0] */
    @SuppressWarnings("unchecked")
    private static final Supplier<? extends BarometerBlock>[][] BAROMETERS = new Supplier[CopperAging.STAGES][2];
    private static final List<Supplier<? extends Block>> ALL = new ArrayList<>();
    public static Supplier<ThermometerBlock> THERMOMETER;
    public static Supplier<WeatherVaneBlock> WEATHER_VANE;
    public static Supplier<AnemometerBlock> ANEMOMETER;
    public static Supplier<WindSockBlock> WIND_SOCK;
    public static Supplier<RainGaugeBlock> RAIN_GAUGE;
    public static Supplier<StormGlassBlock> STORM_GLASS;

    private WIBlocks() {
    }

    public static BarometerBlock barometer(int stage, boolean waxed) {
        return BAROMETERS[stage][waxed ? 1 : 0].get();
    }

    /** All 8 barometer blocks: unwaxed stages 0..3, then waxed stages 0..3. */
    public static List<Block> barometers() {
        List<Block> list = new ArrayList<>();
        for (int waxed = 0; waxed < 2; waxed++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                list.add(BAROMETERS[stage][waxed].get());
            }
        }
        return list;
    }

    /** Every block of the mod, in registration order. */
    public static List<Block> all() {
        return ALL.stream().<Block>map(Supplier::get).toList();
    }

    public static void registerAll(RegistrySink sink) {
        for (int waxed = 0; waxed < 2; waxed++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                int s = stage;
                Supplier<? extends BarometerBlock> block = waxed == 1
                        ? sink.block(CopperAging.barometerId(s, true), p -> new BarometerBlock(s, true, p), () -> copper(s))
                        : sink.block(CopperAging.barometerId(s, false), p -> new WeatheringBarometerBlock(s, p), () -> copper(s).randomTicks());
                BAROMETERS[stage][waxed] = block;
                ALL.add(block);
            }
        }
        THERMOMETER = add(sink.block("thermometer", ThermometerBlock::new, () -> copper(0)));
        WEATHER_VANE = add(sink.block("weather_vane", WeatherVaneBlock::new, () -> copper(0)));
        ANEMOMETER = add(sink.block("anemometer", AnemometerBlock::new, () -> copper(0)));
        WIND_SOCK = add(sink.block("wind_sock", WindSockBlock::new, () -> copper(0)));
        RAIN_GAUGE = add(sink.block("rain_gauge", RainGaugeBlock::new, () -> copper(0)));
        // SPEC.md 5.0: glass sound, strength 0.8, any tool, always drops.
        STORM_GLASS = add(sink.block("storm_glass", StormGlassBlock::new, () -> BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.8F).sound(SoundType.GLASS).noOcclusion()));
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
