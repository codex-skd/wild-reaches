// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Small replacement for Forge's RegistryObject. An entry lazily builds its value and keeps
 * the reference after it has been added to the game registry.
 */
@SuppressWarnings("unused")
public class RegistryObject<T> implements Supplier<T> {
    private final ResourceKey<? extends Registry<?>> registryKey;
    private final ResourceLocation id;
    private final Supplier<? extends T> factory;
    private T value;

    RegistryObject(ResourceKey<? extends Registry<?>> registryKey, ResourceLocation id, Supplier<? extends T> factory) {
        this.registryKey = registryKey;
        this.id = id;
        this.factory = factory;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException("Registry entry " + id + " has not been registered yet");
        }

        return value;
    }

    @SuppressWarnings("unchecked")
    public Holder<T> getHolder() {
        Registry<Object> registry = (Registry<Object>) RegistryHelper.getRegistry((ResourceKey<? extends Registry<Object>>) registryKey);
        return (Holder<T>) registry.getHolderOrThrow(ResourceKey.create((ResourceKey<? extends Registry<Object>>) registryKey, id));
    }

    public boolean isPresent() {
        return value != null;
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    @SuppressWarnings("unchecked")
    public ResourceKey<T> getKey() {
        return (ResourceKey<T>) ResourceKey.create((ResourceKey<? extends Registry<Object>>) registryKey, id);
    }

    void registerValue() {
        if (value == null) {
            value = factory.get();
        }
    }
}
