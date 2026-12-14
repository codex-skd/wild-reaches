// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

import static net.minecraft.core.registries.Registries.ENTITY_TYPE;

@SuppressWarnings("unused")
public class EntityEntry<T extends Entity> implements Supplier<EntityType<T>> {
    private final RegistryObject<EntityType<T>> type;

    protected EntityEntry(RegistryObject<EntityType<T>> type) {
        this.type = type;
    }

    public EntityEntry(RegistryHelper helper, String id, EntityType.Builder<T> builder) {
        type = helper.<EntityType<T>>getOrCreateRegistry(ENTITY_TYPE).register(id,
                () -> builder.build(ResourceLocation.fromNamespaceAndPath(helper.modid, id).toString()));
    }

    @Override
    public EntityType<T> get() {
        return type.get();
    }

    @Environment(EnvType.CLIENT)
    public void registerRenderer(EntityRendererProvider<T> renderer) {
        RegistryHelper.registerEntityRenderer(this, renderer);
    }
}
