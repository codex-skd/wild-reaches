// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;

import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE;

@SuppressWarnings("unused")
public class BlockEntityEntry<T extends BlockEntity> implements Supplier<BlockEntityType<T>> {
    public final RegistryObject<BlockEntityType<T>> type;

    @SafeVarargs
    public BlockEntityEntry(RegistryHelper helper, String id, BlockEntitySupplier<T> constructor, @NotNull Supplier<? extends Block>... blockSuppliers) {
        this.type = helper.<BlockEntityType<T>>getOrCreateRegistry(BLOCK_ENTITY_TYPE).register(id, () -> {
            Block[] blocks = Arrays.stream(blockSuppliers).map(Supplier::get).toArray(Block[]::new);
            return BlockEntityType.Builder.of(constructor, blocks).build(null);
        });
    }

    public BlockEntityEntry(RegistryHelper helper, String id, BlockEntitySupplier<T> constructor, List<Supplier<? extends Block>> blockSuppliers) {
        this.type = helper.<BlockEntityType<T>>getOrCreateRegistry(BLOCK_ENTITY_TYPE).register(id, () -> {
            Block[] blocks = blockSuppliers.stream().map(Supplier::get).toArray(Block[]::new);
            return BlockEntityType.Builder.of(constructor, blocks).build(null);
        });
    }

    @Override
    public BlockEntityType<T> get() {
        return type.get();
    }

    @Environment(EnvType.CLIENT)
    public void registerRenderer(BlockEntityRendererProvider<T> renderer) {
        RegistryHelper.registerBlockEntityRenderer(this, renderer);
    }
}
