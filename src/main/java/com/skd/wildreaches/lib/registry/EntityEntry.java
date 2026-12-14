// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES;

@SuppressWarnings("unused")
public class EntityEntry<T extends Entity> implements Supplier<EntityType<T>> {
    private final RegistryObject<EntityType<T>> type;

    protected EntityEntry(RegistryObject<EntityType<T>> type) {
        this.type = type;
    }

    @SuppressWarnings("unchecked")
    public EntityEntry(RegistryHelper helper, String id, EntityType.Builder<T> builder) {
        DeferredRegister<EntityType<T>> registry = (DeferredRegister<EntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(ENTITY_TYPES);
        type = registry.register(id, () -> builder.build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(helper.modid, id))));
    }

    @Override
    public EntityType<T> get() {
        return type.get();
    }

    public void registerRenderer(EntityRendererProvider<T> renderer) {
        EntityRenderers.register(get(), renderer);
    }
}
