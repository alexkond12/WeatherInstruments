package io.github.alexkond12.weatherinstruments.neoforge;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** NeoForge: DeferredRegisters, registered on the mod bus by {@link #register}. */
final class NeoForgeRegistrySink implements RegistrySink {
    private final DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, WeatherInstruments.MOD_ID);
    private final DeferredRegister<Item> items = DeferredRegister.create(Registries.ITEM, WeatherInstruments.MOD_ID);
    private final DeferredRegister<BlockEntityType<?>> blockEntities =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WeatherInstruments.MOD_ID);

    void register(IEventBus modBus) {
        blocks.register(modBus);
        items.register(modBus);
        blockEntities.register(modBus);
    }

    @Override
    public <B extends Block> Supplier<B> block(String name, Function<BlockBehaviour.Properties, B> factory,
                                               Supplier<BlockBehaviour.Properties> properties) {
        return blocks.register(name, id -> factory.apply(properties.get().setId(ResourceKey.create(Registries.BLOCK, id))));
    }

    @Override
    public <I extends Item> Supplier<I> item(String name, Function<Item.Properties, I> factory, Supplier<Item.Properties> properties) {
        return items.register(name, id -> factory.apply(properties.get().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String name, BiFunction<BlockPos, BlockState, T> factory,
                                                                             Supplier<Collection<? extends Block>> validBlocks) {
        return blockEntities.register(name, () -> new BlockEntityType<>(factory::apply, Set.copyOf(validBlocks.get())));
    }
}
