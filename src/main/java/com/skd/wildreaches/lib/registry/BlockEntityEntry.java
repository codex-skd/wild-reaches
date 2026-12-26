// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nonnull;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static net.minecraftforge.registries.ForgeRegistries.BLOCK_ENTITY_TYPES;

@SuppressWarnings("unused")
public class BlockEntityEntry<T extends BlockEntity> implements Supplier<BlockEntityType<T>> {
    public final RegistryObject<BlockEntityType<T>> type;

    @SafeVarargs
    @SuppressWarnings("unchecked")
    public BlockEntityEntry(RegistryHelper helper, String id, BlockEntitySupplier<T> constructor, @Nonnull Supplier<? extends Block>... blockSuppliers) {
        DeferredRegister<BlockEntityType<T>> registry = (DeferredRegister<BlockEntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(BLOCK_ENTITY_TYPES);
        this.type = registry.register(id, () -> {
            Block[] blocks = Arrays.stream(blockSuppliers).map(Supplier::get).toArray(Block[]::new);
            return BlockEntityType.Builder.of(constructor, blocks).build(null);
        });
    }

    @SuppressWarnings("unchecked")
    public BlockEntityEntry(RegistryHelper helper, String id, BlockEntitySupplier<T> constructor, List<Supplier<? extends Block>> blockSuppliers) {
        DeferredRegister<BlockEntityType<T>> registry = (DeferredRegister<BlockEntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(BLOCK_ENTITY_TYPES);
        this.type = registry.register(id, () -> {
            Block[] blocks = blockSuppliers.stream().map(Supplier::get).toArray(Block[]::new);
            return BlockEntityType.Builder.of(constructor, blocks).build(null);
        });
    }

    @Override
    public BlockEntityType<T> get() {
        return type.get();
    }

    @OnlyIn(Dist.CLIENT)
    public void registerRenderer(BlockEntityRendererProvider<T> renderer) {
        BlockEntityRenderers.register(get(), renderer);
    }
}
