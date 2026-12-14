// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModBiomes;
import com.skd.wildreaches.core.registry.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.function.Predicate;

/**
 * Fabric equivalent of the 23 Forge biome modifiers shipped under
 * {@code data/wild_reaches/forge/biome_modifier} (kept on disk, excluded from the jar).
 */
public final class WRBiomeModifiers {
    private static final GenerationStep.Decoration VEGETAL_DECORATION = GenerationStep.Decoration.VEGETAL_DECORATION;
    private static final GenerationStep.Decoration UNDERGROUND_ORES = GenerationStep.Decoration.UNDERGROUND_ORES;

    private WRBiomeModifiers() {
    }

    public static void register() {
        // forge:add_features
        addFeature("alpine_flowers", BiomeSelectors.tag(biomeTag("alpine_biomes")), VEGETAL_DECORATION,
                WRConfig.Flora.alpineFlowers.get());
        addFeature("arctic_flowers", BiomeSelectors.tag(BiomeTags.IS_TAIGA), VEGETAL_DECORATION,
                WRConfig.Flora.arcticFlowers.get());
        addFeature("cactus_flowers", BiomeSelectors.includeByKey(Biomes.DESERT), VEGETAL_DECORATION,
                WRConfig.Flora.cactusFlowers.get());
        addFeature("caribou_moss", BiomeSelectors.tag(biomeTag("caribou_moss_biomes")), VEGETAL_DECORATION, true);
        addFeature("flower_flower_forest_modded", BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST), VEGETAL_DECORATION,
                WRConfig.Flora.fieldFlowers.get());
        addFeature("flower_meadow_modded", BiomeSelectors.includeByKey(Biomes.MEADOW), VEGETAL_DECORATION,
                WRConfig.Flora.fieldFlowers.get());
        addFeature("flower_plains_modded", BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS), VEGETAL_DECORATION,
                WRConfig.Flora.fieldFlowers.get());
        addFeature("forest_flowers", BiomeSelectors.tag(BiomeTags.IS_FOREST), VEGETAL_DECORATION,
                WRConfig.Flora.forestFlowers.get());
        addFeature("forest_hazel_trees", BiomeSelectors.tag(BiomeTags.IS_FOREST), VEGETAL_DECORATION,
                WRConfig.Trees.hazel.get());
        addFeature("hanging_moss_patch", BiomeSelectors.includeByKey(Biomes.LUSH_CAVES), VEGETAL_DECORATION,
                WRConfig.Flora.hangingMoss.get());
        addFeature("lotus", BiomeSelectors.tag(BiomeTags.IS_JUNGLE), VEGETAL_DECORATION,
                WRConfig.Flora.lotus.get());
        addFeature("mossy_gravel_disk", BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP), UNDERGROUND_ORES,
                WRConfig.Misc.mossyGravel.get());
        addFeature("peat_disk", BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP), UNDERGROUND_ORES, true);
        addFeature("plains_apple_trees",
                BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, ModBiomes.LUSH_PLAINS),
                VEGETAL_DECORATION, WRConfig.Trees.apple.get());
        addFeature("rare_larch_trees", BiomeSelectors.tag(biomeTag("larch_rare_biomes")), VEGETAL_DECORATION,
                WRConfig.Trees.larch.get());
        addFeature("savanna_flowers", BiomeSelectors.tag(BiomeTags.IS_SAVANNA), VEGETAL_DECORATION,
                WRConfig.Flora.savannaFlowers.get());
        addFeature("sour_berries", BiomeSelectors.tag(BiomeTags.IS_TAIGA), VEGETAL_DECORATION,
                WRConfig.Flora.sourBerries.get());
        addFeature("sparse_larch_trees", BiomeSelectors.tag(biomeTag("alpine_biomes")), VEGETAL_DECORATION,
                WRConfig.Trees.larch.get());
        addFeature("swamp_flowers", BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP), VEGETAL_DECORATION,
                WRConfig.Flora.swampFlowers.get());
        addFeature("swamp_reeds", BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP), VEGETAL_DECORATION,
                WRConfig.Flora.swampReeds.get());
        addFeature("sweet_peas", BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST), VEGETAL_DECORATION,
                WRConfig.Flora.sweetPeas.get());
        addFeature("wither_roses", BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY), VEGETAL_DECORATION, true);

        // forge:add_spawns
        if (WRConfig.Fauna.butterflies.get()) {
            BiomeModifications.addSpawn(BiomeSelectors.tag(biomeTag("spawns_butterflies")),
                    MobCategory.AMBIENT, ModEntities.BUTTERFLY.get(), 10, 4, 8);
        }

        // forge:remove_features
        if (WRConfig.Flora.fieldFlowers.get()) {
            removeFeature("flower_flower_forest_replace_vanilla", BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST),
                    VEGETAL_DECORATION, vanillaPlacedFeature("flower_flower_forest"));
            removeFeature("flower_meadow_replace_vanilla", BiomeSelectors.includeByKey(Biomes.MEADOW),
                    VEGETAL_DECORATION, vanillaPlacedFeature("flower_meadow"));
            removeFeature("flower_plains_replace_vanilla",
                    BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS),
                    VEGETAL_DECORATION, vanillaPlacedFeature("flower_plains"));
        }
    }

    private static void addFeature(String id, Predicate<BiomeSelectionContext> selector,
                                   GenerationStep.Decoration step, boolean enabled) {
        if (enabled) {
            BiomeModifications.addFeature(selector, step, placedFeature(id));
        }
    }

    private static void removeFeature(String id, Predicate<BiomeSelectionContext> selector,
                                      GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        BiomeModifications.create(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, id))
                .add(ModificationPhase.REMOVALS, selector,
                        context -> context.getGenerationSettings().removeFeature(step, feature));
    }

    private static ResourceKey<PlacedFeature> placedFeature(String id) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, id));
    }

    private static ResourceKey<PlacedFeature> vanillaPlacedFeature(String id) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.withDefaultNamespace(id));
    }

    private static TagKey<Biome> biomeTag(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, path));
    }
}
