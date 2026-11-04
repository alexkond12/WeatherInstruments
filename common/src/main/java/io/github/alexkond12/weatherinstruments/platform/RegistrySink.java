package io.github.alexkond12.weatherinstruments.platform;

import net.minecraft.core.BlockPos;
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

/**
 * How a loader registers the mod's content (SPEC.md 3.4). {@code common} describes the content with
 * factories; each loader implements this with its own registry API (Fabric: {@code Registry.register},
 * NeoForge/Forge: {@code DeferredRegister}).
 *
 * <p>Since 26.1 a block or item needs its registry key in its properties before it is constructed,
 * so the sink sets the id ({@code Properties.setId}) and then calls the factory. The returned
 * suppliers may only be used after registration.</p>
 */
public interface RegistrySink {
    <B extends Block> Supplier<B> block(String name, Function<BlockBehaviour.Properties, B> factory,
                                        Supplier<BlockBehaviour.Properties> properties);

    <I extends Item> Supplier<I> item(String name, Function<Item.Properties, I> factory, Supplier<Item.Properties> properties);

    /**
     * Block entity types are created by the loader: the {@code BlockEntityType} constructor and its
     * factory interface are not public in every supported Minecraft version (private in 26.1.2).
     */
    <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String name, BiFunction<BlockPos, BlockState, T> factory,
                                                                      Supplier<Collection<? extends Block>> blocks);

    /**
     * Registers a creative mode tab listing {@code items}. The loader creates the builder (the vanilla
     * one needs a fixed row and column, the loaders put mod tabs on extra pages) and adds the items:
     * the tab output type is protected in vanilla and only made public by the loaders.
     */
    void creativeTab(String name, UnaryOperator<CreativeModeTab.Builder> configure, Supplier<List<Item>> items);
}
