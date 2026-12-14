// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.region.ModSurfaceRules;
import com.skd.wildreaches.common.world.region.WildReachesRegion;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.TerraBlenderApi;

public final class ModRegions implements TerraBlenderApi {
    public ModRegions() {
    }

    @Override
    public void onTerraBlenderInitialized() {
        WildReaches.ensureConfig();
        WildReaches.ensureRegistered();
        register();
    }

    public static void register() {
        int weight = WRConfig.Biomes.biomeWeight.get();
        if (weight > 0) {
            Regions.register(new WildReachesRegion(weight));
        }
        if (WRConfig.Biomes.lushPlains.get()) {
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, WildReaches.MOD_ID, ModSurfaceRules.makeRules());
        }
    }
}
