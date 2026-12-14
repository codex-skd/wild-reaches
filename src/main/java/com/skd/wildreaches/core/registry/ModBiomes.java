// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public class ModBiomes {
    public static final ResourceKey<Biome> BOREAL_FOREST = key("boreal_forest");
    public static final ResourceKey<Biome> BOREAL_FOREST_CLEARING = key("boreal_forest_clearing");
    public static final ResourceKey<Biome> SNOWY_BOREAL_FOREST = key("snowy_boreal_forest");
    public static final ResourceKey<Biome> SNOWY_BOREAL_FOREST_CLEARING = key("snowy_boreal_forest_clearing");
    public static final ResourceKey<Biome> GINKGO_GROVE = key("ginkgo_grove");
    public static final ResourceKey<Biome> LUSH_PLAINS = key("lush_plains");

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, name));
    }
}
