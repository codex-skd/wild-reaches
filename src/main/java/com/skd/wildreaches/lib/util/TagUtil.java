// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

@SuppressWarnings("unused")
public final class TagUtil {
    public TagKey<Block> blockTag(String modid, String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(modid, name));
    }

    public TagKey<Item> itemTag(String modid, String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(modid, name));
    }

    public TagKey<EntityType<?>> entityTag(String modid, String name) {
        return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(modid, name));
    }

    public TagKey<Biome> biomeTag(String modid, String name) {
        return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(modid, name));
    }
}
