// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;


import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE;

@SuppressWarnings("unused")
public class BlockEntityEntry<T extends BlockEntity> implements Supplier<BlockEntityType<T>> {
    public final Supplier<BlockEntityType<T>> type;

    @SafeVarargs
    @SuppressWarnings("unchecked")
    public BlockEntityEntry(RegistryHelper helper, String id, FabricBlockEntityTypeBuilder.Factory<T> constructor, @NotNull Supplier<? extends Block>... blockSuppliers) {
        DeferredRegister<BlockEntityType<T>> registry = (DeferredRegister<BlockEntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(BLOCK_ENTITY_TYPE);
        this.type = registry.register(id, () -> {
            Block[] blocks = Arrays.stream(blockSuppliers).map(Supplier::get).toArray(Block[]::new);
            return FabricBlockEntityTypeBuilder.create(constructor, blocks).build();
        });
    }

    @SuppressWarnings("unchecked")
    public BlockEntityEntry(RegistryHelper helper, String id, FabricBlockEntityTypeBuilder.Factory<T> constructor, List<Supplier<? extends Block>> blockSuppliers) {
        DeferredRegister<BlockEntityType<T>> registry = (DeferredRegister<BlockEntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(BLOCK_ENTITY_TYPE);
        this.type = registry.register(id, () -> {
            Block[] blocks = blockSuppliers.stream().map(Supplier::get).toArray(Block[]::new);
            return FabricBlockEntityTypeBuilder.create(constructor, blocks).build();
        });
    }

    @Override
    public BlockEntityType<T> get() {
        return type.get();
    }

    public <S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerRenderer(BlockEntityRendererProvider<T, S> renderer) {
        BlockEntityRenderers.register(get(), renderer);
    }
}
