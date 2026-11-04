package io.github.alexkond12.weatherinstruments.forge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Forge: DeferredRegisters, registered on the mod bus group by {@link #register}. */
final class ForgeRegistrySink implements RegistrySink {
    private final DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, WeatherInstruments.MOD_ID);
    private final DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, WeatherInstruments.MOD_ID);
    private final DeferredRegister<BlockEntityType<?>> blockEntities =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WeatherInstruments.MOD_ID);
    private final DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WeatherInstruments.MOD_ID);

    void register(BusGroup modBusGroup) {
        blocks.register(modBusGroup);
        items.register(modBusGroup);
        blockEntities.register(modBusGroup);
        tabs.register(modBusGroup);
    }

    @Override
    public <B extends Block> Supplier<B> block(String name, Function<BlockBehaviour.Properties, B> factory,
                                               Supplier<BlockBehaviour.Properties> properties) {
        return blocks.register(name, () -> factory.apply(properties.get().setId(blocks.key(name))));
    }

    @Override
    public <I extends Item> Supplier<I> item(String name, Function<Item.Properties, I> factory, Supplier<Item.Properties> properties) {
        return items.register(name, () -> factory.apply(properties.get().setId(items.key(name))));
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String name, BiFunction<BlockPos, BlockState, T> factory,
                                                                             Supplier<Collection<? extends Block>> validBlocks) {
        return blockEntities.register(name, () -> new BlockEntityType<>(factory::apply, Set.copyOf(validBlocks.get())));
    }

    @Override
    public void creativeTab(String name, UnaryOperator<CreativeModeTab.Builder> configure, Supplier<List<Item>> items) {
        tabs.register(name, () -> configure.apply(CreativeModeTab.builder())
                .displayItems((parameters, output) -> items.get().forEach(output::accept)).build());
    }
}
