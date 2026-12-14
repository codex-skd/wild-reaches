// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.region;

import com.skd.wildreaches.core.registry.ModBiomes;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.material.VanillaMaterialConditions;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import terrablender.api.MaterialRuleManager;

public final class ModSurfaceRules {
    private ModSurfaceRules() {
    }

    public static MaterialRuleManager.RuleBuilder makeRules() {
        return registryAccess -> {
            HolderGetter<Biome> biomes = registryAccess.lookupOrThrow(Registries.BIOME);
            HolderGetter<MaterialCondition> conditions = registryAccess.lookupOrThrow(Registries.MATERIAL_CONDITION);
            return MaterialRules.ifTrue(MaterialRules.isBiome(biomes, ModBiomes.LUSH_PLAINS),
                    MaterialRules.ifTrue(MaterialRules.abovePreliminarySurface(),
                            MaterialRules.ifTrue(MaterialRules.getCondition(conditions, VanillaMaterialConditions.ON_FLOOR),
                                    MaterialRules.ifTrue(MaterialRules.waterBlockCheck(0, 0),
                                            MaterialRules.state(ModBlocks.FLOWERING_GRASS.get().defaultBlockState())))));
        };
    }
}
