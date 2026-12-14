// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.region;

import com.skd.wildreaches.core.registry.ModBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.Optional;

@SuppressWarnings("unchecked")
public final class BiomeTables {
    private static final float TOLERANCE = 1e-3f;

    private static final float[][] TEMPERATURE = {
            {-1.0f, -0.45f}, {-0.45f, -0.15f}, {-0.15f, 0.2f}, {0.2f, 0.55f}, {0.55f, 1.0f}
    };
    private static final float[][] HUMIDITY = {
            {-1.0f, -0.35f}, {-0.35f, -0.1f}, {-0.1f, 0.1f}, {0.1f, 0.3f}, {0.3f, 1.0f}
    };

    private static final ResourceKey<Biome>[][] VANILLA_MIDDLE = new ResourceKey[][] {
            {Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA},
            {Biomes.PLAINS, Biomes.PLAINS, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA},
            {Biomes.FLOWER_FOREST, Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST},
            {Biomes.SAVANNA, Biomes.SAVANNA, Biomes.FOREST, Biomes.JUNGLE, Biomes.JUNGLE},
            {Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT}
    };
    private static final ResourceKey<Biome>[][] VANILLA_PLATEAU = new ResourceKey[][] {
            {Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.SNOWY_TAIGA},
            {Biomes.MEADOW, Biomes.MEADOW, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA},
            {Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.DARK_FOREST},
            {Biomes.SAVANNA, Biomes.SAVANNA, Biomes.FOREST, Biomes.JUNGLE, Biomes.JUNGLE},
            {Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT}
    };

    private static final ResourceKey<Biome>[][] MIDDLE = new ResourceKey[][] {
            {null, null, ModBiomes.SNOWY_BOREAL_FOREST, ModBiomes.SNOWY_BOREAL_FOREST, ModBiomes.BOREAL_FOREST},
            {null, null, null, ModBiomes.BOREAL_FOREST, ModBiomes.BOREAL_FOREST},
            {null, null, ModBiomes.LUSH_PLAINS, ModBiomes.LUSH_PLAINS, null},
            {null, null, null, null, null},
            {null, null, null, null, null}
    };
    private static final ResourceKey<Biome>[][] MIDDLE_VARIANT = new ResourceKey[][] {
            {null, null, ModBiomes.SNOWY_BOREAL_FOREST, ModBiomes.SNOWY_BOREAL_FOREST_CLEARING, ModBiomes.BOREAL_FOREST},
            {null, null, null, ModBiomes.BOREAL_FOREST_CLEARING, ModBiomes.BOREAL_FOREST},
            {null, null, ModBiomes.LUSH_PLAINS, ModBiomes.LUSH_PLAINS, null},
            {null, null, null, null, null},
            {null, null, null, null, null}
    };
    private static final ResourceKey<Biome>[][] PLATEAU = new ResourceKey[][] {
            {null, null, ModBiomes.SNOWY_BOREAL_FOREST, null, null},
            {null, null, ModBiomes.BOREAL_FOREST, null, null},
            {null, null, null, ModBiomes.GINKGO_GROVE, null},
            {null, null, null, ModBiomes.GINKGO_GROVE, null},
            {null, null, null, null, null}
    };
    private static final ResourceKey<Biome>[][] PLATEAU_VARIANT = new ResourceKey[][] {
            {null, null, ModBiomes.SNOWY_BOREAL_FOREST_CLEARING, null, null},
            {null, null, ModBiomes.BOREAL_FOREST_CLEARING, null, null},
            {null, null, ModBiomes.GINKGO_GROVE, ModBiomes.GINKGO_GROVE, null},
            {null, null, ModBiomes.GINKGO_GROVE, ModBiomes.GINKGO_GROVE, null},
            {null, null, null, null, null}
    };

    private BiomeTables() {
    }

    public static Optional<ResourceKey<Biome>> pick(Climate.ParameterPoint point, ResourceKey<Biome> vanillaKey) {
        int temperature = matchRange(point.temperature(), TEMPERATURE);
        if (temperature < 0) {
            return Optional.empty();
        }
        int humidity = matchRange(point.humidity(), HUMIDITY);
        if (humidity < 0) {
            return Optional.empty();
        }

        float erosionMin = Climate.unquantizeCoord(point.erosion().min());
        float erosionMax = Climate.unquantizeCoord(point.erosion().max());
        boolean plateau;
        if (erosionMax <= -0.375f + TOLERANCE) {
            plateau = true;
        } else if (erosionMin >= -0.375f - TOLERANCE) {
            plateau = false;
        } else {
            return Optional.empty();
        }

        float continentalnessMin = Climate.unquantizeCoord(point.continentalness().min());
        if (continentalnessMin < -0.11f - TOLERANCE) {
            return Optional.empty();
        }

        if (!vanillaKey.equals(VANILLA_MIDDLE[temperature][humidity])
                && !vanillaKey.equals(VANILLA_PLATEAU[temperature][humidity])) {
            return Optional.empty();
        }

        float weirdnessMax = Climate.unquantizeCoord(point.weirdness().max());
        boolean variant = plateau ? weirdnessMax >= -TOLERANCE : weirdnessMax >= 0.7666667f - TOLERANCE;

        ResourceKey<Biome>[][] table = plateau
                ? (variant ? PLATEAU_VARIANT : PLATEAU)
                : (variant ? MIDDLE_VARIANT : MIDDLE);
        ResourceKey<Biome> replacement = table[temperature][humidity];
        if (replacement == null && variant) {
            replacement = (plateau ? PLATEAU : MIDDLE)[temperature][humidity];
        }
        return Optional.ofNullable(replacement);
    }

    private static int matchRange(Climate.Parameter parameter, float[][] ranges) {
        float min = Climate.unquantizeCoord(parameter.min());
        float max = Climate.unquantizeCoord(parameter.max());
        for (int i = 0; i < ranges.length; i++) {
            if (Math.abs(min - ranges[i][0]) < TOLERANCE && Math.abs(max - ranges[i][1]) < TOLERANCE) {
                return i;
            }
        }
        return -1;
    }
}
