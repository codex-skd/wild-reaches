// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nonnull;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static net.minecraftforge.registries.ForgeRegistries.BLOCKS;
import static net.minecraftforge.registries.ForgeRegistries.ITEMS;

@SuppressWarnings("unused")
public class BlockEntry<T extends Block> implements Supplier<T>, ItemLike {
    public final RegistryObject<T> block;

    private BlockEntry(RegistryHelper registryHelper, String id, Supplier<T> constructor) {
        block = registryHelper.getOrCreateRegistry(BLOCKS).register(id, constructor);
    }

    private BlockEntry(RegistryHelper registryHelper, String id, Supplier<T> constructor, Function<Block, ? extends BlockItem> itemConstructor) {
        block = registryHelper.getOrCreateRegistry(BLOCKS).register(id, constructor);
        registryHelper.getOrCreateRegistry(ITEMS).register(id, () -> itemConstructor.apply(block.get()));
    }

    public boolean hasItemForm() {
        return block.get().asItem() != Items.AIR;
    }

    public BlockState defaultBlockState() {
        return block.get().defaultBlockState();
    }

    public ItemStack makeStack() {
        return makeStack(1);
    }

    public ItemStack makeStack(int amount) {
        return new ItemStack(asItem(), amount);
    }

    @Override
    public T get() {
        return block.get();
    }

    @Override
    @Nonnull
    public Item asItem() {
        if (!hasItemForm()) {
            throw new NullPointerException(String.format("The block %s doesn't have an item form!", BuiltInRegistries.BLOCK.getKey(get())));
        }

        return block.get().asItem();
    }

    public static class Builder<T extends Block> {
        protected RegistryHelper helper;

        protected String id;
        protected Supplier<T> constructor;
        protected Function<Block, ? extends BlockItem> blockItemConstructor;
        protected boolean noItemForm = false;

        protected RegistryHelper.BlockRenderType renderType = RegistryHelper.BlockRenderType.SOLID;

        public Builder(RegistryHelper helper, String id, Supplier<T> constructor) {
            this.helper = helper;
            this.id = id;
            this.constructor = constructor;
        }

        public Builder(RegistryHelper helper, String id, Function<BlockBehaviour.Properties, T> constructor, BlockBehaviour.Properties properties) {
            this(helper, id, () -> constructor.apply(properties));
        }

        public BlockEntry<T> build() {
            BlockEntry<T> entry;
            if (noItemForm) {
                entry = new BlockEntry<T>(helper, id, constructor);
            } else if (blockItemConstructor != null) {
                entry = new BlockEntry<T>(helper, id, constructor, blockItemConstructor);
            } else {
                entry = new BlockEntry<T>(helper, id, constructor, block -> new BlockItem(block, new Item.Properties()));
            }

            if (renderType != RegistryHelper.BlockRenderType.SOLID) {
                helper.setBlockRenderType(entry, renderType);
            }

            return entry;
        }

        // Item form
        public Builder<T> blockItem(Function<Block, ? extends BlockItem> blockItemConstructor) {
            this.blockItemConstructor = blockItemConstructor;
            return this;
        }

        public Builder<T> blockItem(BiFunction<Block, Item.Properties, ? extends BlockItem> blockItemConstructor, Item.Properties properties) {
            this.blockItemConstructor = block -> blockItemConstructor.apply(block, properties);
            return this;
        }

        public Builder<T> tallBlockItem(Item.Properties properties) {
            return this.blockItem(DoubleHighBlockItem::new, properties);
        }

        public Builder<T> wallOrFloorItem(BlockEntry<?> wallBlock, Item.Properties properties, Direction attachmentDirection) {
            return this.blockItem(block -> new StandingAndWallBlockItem(wallBlock.get(), block, properties, attachmentDirection));
        }

        public Builder<T> blockItem(Item.Properties properties) {
            return this.blockItem(BlockItem::new, properties);
        }

        public Builder<T> noItemForm() {
            this.noItemForm = true;
            return this;
        }

        // Render types
        public Builder<T> renderType(RegistryHelper.BlockRenderType type) {
            this.renderType = type;
            return this;
        }

        public Builder<T> cutoutRender() {
            return this.renderType(RegistryHelper.BlockRenderType.CUTOUT);
        }

        public Builder<T> cutoutMippedRender() {
            return this.renderType(RegistryHelper.BlockRenderType.CUTOUT_MIPPED);
        }

        public Builder<T> transculentRender() {
            return this.renderType(RegistryHelper.BlockRenderType.TRANSCULENT);
        }
    }
}
