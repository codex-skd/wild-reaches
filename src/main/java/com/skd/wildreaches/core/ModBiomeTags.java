// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomeTags {
    public static void init() {
        // Called to force static initialization
    }

    public static final TagKey<Biome> SPAWNS_BUTTERFLIES = createTag("spawns_butterflies");
    public static final TagKey<Biome> SPAWNS_PLAINS_BUTTERFLIES = createTag("spawns_plains_butterflies");
    public static final TagKey<Biome> SPAWNS_FOREST_BUTTERFLIES = createTag("spawns_forest_butterflies");
    public static final TagKey<Biome> SPAWNS_MOUNTAIN_BUTTERFLIES = createTag("spawns_mountain_butterflies");

    private static TagKey<Biome> createTag(String name) {
        return TagKey.create(Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, name));
    }
}
