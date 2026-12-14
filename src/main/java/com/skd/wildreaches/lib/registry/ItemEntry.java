// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;


import org.jetbrains.annotations.NotNull;
import java.util.function.Supplier;

import static net.minecraft.core.registries.Registries.ITEM;

@SuppressWarnings("unused")
public class ItemEntry<T extends Item> implements Supplier<T>, ItemLike {
    private final Supplier<T> item;

    public ItemEntry(RegistryHelper registryHelper, String id, Supplier<T> constructor) {
        item = registryHelper.getOrCreateRegistry(ITEM).register(id, constructor);
    }

    @Override
    public T get() {
        return item.get();
    }

    @Override
    @NotNull
    public Item asItem() {
        return item.get();
    }

    public ItemStack makeStack() {
        return makeStack(1);
    }

    public ItemStack makeStack(int amount) {
        return new ItemStack(asItem(), amount);
    }
}
