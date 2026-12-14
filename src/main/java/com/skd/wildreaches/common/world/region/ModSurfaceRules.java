// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.region;

import com.skd.wildreaches.core.registry.ModBiomes;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import terrablender.api.SurfaceRuleManager;

public final class ModSurfaceRules {
    private ModSurfaceRules() {
    }

    public static SurfaceRuleManager.RuleBuilder makeRules() {
        return biomeGetter -> SurfaceRules.ifTrue(SurfaceRules.isBiome(biomeGetter, ModBiomes.LUSH_PLAINS),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR,
                                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(0, 0),
                                        SurfaceRules.state(ModBlocks.FLOWERING_GRASS.get().defaultBlockState())))));
    }
}
