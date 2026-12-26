// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.region;

import com.mojang.datafixers.util.Pair;
import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModBiomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.Optional;
import java.util.function.Consumer;

public class WildReachesRegion extends Region {
    public WildReachesRegion(int weight) {
        super(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "overworld"), RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        new OverworldBiomeBuilder().addBiomes(pair -> {
            Climate.ParameterPoint point = pair.getFirst();
            Optional<ResourceKey<Biome>> replacement = BiomeTables.pick(point, pair.getSecond());
            if (replacement.isEmpty() || !isEnabled(replacement.get())) {
                return;
            }
            mapper.accept(Pair.of(point, replacement.get()));
        });
    }

    private static boolean isEnabled(ResourceKey<Biome> biome) {
        if (biome.equals(ModBiomes.BOREAL_FOREST) || biome.equals(ModBiomes.BOREAL_FOREST_CLEARING)
                || biome.equals(ModBiomes.SNOWY_BOREAL_FOREST) || biome.equals(ModBiomes.SNOWY_BOREAL_FOREST_CLEARING)) {
            return WRConfig.Biomes.borealForest.get();
        }
        if (biome.equals(ModBiomes.GINKGO_GROVE)) {
            return WRConfig.Biomes.ginkgoGrove.get();
        }
        if (biome.equals(ModBiomes.LUSH_PLAINS)) {
            return WRConfig.Biomes.lushPlains.get();
        }
        return false;
    }
}
