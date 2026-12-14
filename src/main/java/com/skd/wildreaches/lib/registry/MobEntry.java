// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES;

@SuppressWarnings("unused")
public class MobEntry<T extends Mob> extends EntityEntry<T> {
    public final ItemEntry<SpawnEggItem> SPAWN_EGG;

    protected MobEntry(RegistryObject<EntityType<T>> type, ItemEntry<SpawnEggItem> spawnEgg) {
        super(type);
        SPAWN_EGG = spawnEgg;
    }

    public static class Builder<T extends Mob> {
        private final RegistryHelper helper;
        private final String id;
        private final EntityType.Builder<T> typeBuilder;

        boolean spawnEgg = false;
        int primaryEggColor;
        int secondaryEggColor;

        protected Supplier<AttributeSupplier> attributeSupplier = null;

        public Builder(RegistryHelper helper, String id, EntityType.Builder<T> typeBuilder) {
            this.helper = helper;
            this.id = id;
            this.typeBuilder = typeBuilder;
        }

        public Builder<T> withSpawnEgg(int primaryColor, int secondaryColor) {
            this.spawnEgg = true;
            this.primaryEggColor = primaryColor;
            this.secondaryEggColor = secondaryColor;
            return this;
        }

        public Builder<T> withAttributes(Supplier<AttributeSupplier> attributeSupplier) {
            this.attributeSupplier = attributeSupplier;
            return this;
        }

        @SuppressWarnings("unchecked")
        public MobEntry<T> build() {
            DeferredRegister<EntityType<T>> registry = (DeferredRegister<EntityType<T>>) (DeferredRegister<?>) helper.getOrCreateRegistry(ENTITY_TYPES);
            var type = registry.register(id, () -> typeBuilder.build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(helper.modid, id))));
            var egg = spawnEgg ? helper.createSpawnEgg(id, type) : null;

            var mob = new MobEntry<T>(type, egg);

            if (attributeSupplier != null) {
                helper.setEntityAttributes(mob, attributeSupplier);
            }

            return mob;
        }
    }
}
