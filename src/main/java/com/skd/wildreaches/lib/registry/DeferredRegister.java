// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import com.google.common.collect.Lists;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.Supplier;

/**
 * Minimal stand-in for Forge's DeferredRegister. Entries are created up-front but only
 * registered with the game when {@link #register()} is called by the mod initializer.
 */
@SuppressWarnings("unused")
public class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modid;
    private final List<RegistryObject<? extends T>> entries = Lists.newArrayList();

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        this.registryKey = registryKey;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        return new DeferredRegister<>(registryKey, modid);
    }

    @SuppressWarnings("unchecked")
    public static <T> DeferredRegister<T> createUnchecked(ResourceKey<? extends Registry<?>> registryKey, String modid) {
        return new DeferredRegister<>((ResourceKey<? extends Registry<T>>) (ResourceKey<?>) registryKey, modid);
    }

    public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> factory) {
        RegistryObject<I> entry = new RegistryObject<>(registryKey, ResourceLocation.fromNamespaceAndPath(modid, name), factory);
        entries.add(entry);
        return entry;
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return registryKey;
    }

    public void register() {
        Registry<T> registry = RegistryHelper.getRegistry(registryKey);
        for (RegistryObject<? extends T> entry : entries) {
            if (entry.isPresent()) {
                continue;
            }

            entry.registerValue();
            Registry.register(registry, entry.getId(), entry.get());
        }
    }

    public List<RegistryObject<? extends T>> getEntries() {
        return entries;
    }
}
