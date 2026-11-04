package io.github.alexkond12.weatherinstruments.fabric;

import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.platform.RegistrySink;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Fabric registers immediately, so every supplier just returns the registered object. */
final class FabricRegistrySink implements RegistrySink {
    @Override
    public <B extends Block> Supplier<B> block(String name, Function<BlockBehaviour.Properties, B> factory,
                                               Supplier<BlockBehaviour.Properties> properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, WeatherInstruments.id(name));
        B block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.get().setId(key)));
        return () -> block;
    }

    @Override
    public <I extends Item> Supplier<I> item(String name, Function<Item.Properties, I> factory, Supplier<Item.Properties> properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, WeatherInstruments.id(name));
        I item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.get().setId(key)));
        return () -> item;
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String name, BiFunction<BlockPos, BlockState, T> factory,
                                                                             Supplier<Collection<? extends Block>> blocks) {
        BlockEntityType<T> type = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, WeatherInstruments.id(name),
                FabricBlockEntityTypeBuilder.<T>create(factory::apply).addBlocks(blocks.get()).build());
        return () -> type;
    }

    @Override
    public void creativeTab(String name, UnaryOperator<CreativeModeTab.Builder> configure, Supplier<List<Item>> items) {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, WeatherInstruments.id(name),
                configure.apply(FabricCreativeModeTab.builder())
                .displayItems((parameters, output) -> items.get().forEach(output::accept)).build());
    }
}
