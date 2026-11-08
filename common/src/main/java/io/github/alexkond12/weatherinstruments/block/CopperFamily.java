package io.github.alexkond12.weatherinstruments.block;

import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The 8 blocks of one copper instrument: 4 copper stages, each plain and waxed, like a vanilla copper
 * block (SPEC.md 4.4). Plain stage 0 keeps the instrument's original id, e.g. {@code thermometer};
 * the others are {@code exposed_thermometer} .. {@code waxed_oxidized_thermometer}.
 */
public final class CopperFamily {
    private final String name;
    /** [stage][waxed ? 1 : 0] */
    @SuppressWarnings("unchecked")
    private final Supplier<? extends InstrumentBlock>[][] blocks = new Supplier[CopperAging.STAGES][2];

    public CopperFamily(String name) {
        this.name = name;
    }

    /** Id of the plain, unaffected block, e.g. {@code thermometer}. */
    public String name() {
        return name;
    }

    public String id(int stage, boolean waxed) {
        return CopperAging.id(name, stage, waxed);
    }

    public InstrumentBlock block(int stage, boolean waxed) {
        return blocks[stage][waxed ? 1 : 0].get();
    }

    /** All 8 blocks: plain stages 0..3, then waxed stages 0..3 (also the creative tab order). */
    public List<Block> blocks() {
        List<Block> list = new ArrayList<>();
        for (int waxed = 0; waxed < 2; waxed++) {
            for (int stage = 0; stage < CopperAging.STAGES; stage++) {
                list.add(blocks[stage][waxed].get());
            }
        }
        return list;
    }

    void set(int stage, boolean waxed, Supplier<? extends InstrumentBlock> block) {
        blocks[stage][waxed ? 1 : 0] = block;
    }
}
