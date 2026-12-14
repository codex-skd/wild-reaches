// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.feature.CactusFlowerFeature;
import com.skd.wildreaches.common.world.feature.CaribouMossFeature;
import com.skd.wildreaches.common.world.feature.HangingMossFeature;
import com.skd.wildreaches.common.world.feature.SwampReedsFeature;
import com.skd.wildreaches.common.world.feature.SweetPeasFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import com.skd.wildreaches.lib.registry.RegistryObject;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.FEATURE);

    public static final RegistryObject<CactusFlowerFeature> CACTUS_FLOWERS =
            FEATURES.register("cactus_flowers", CactusFlowerFeature::new);
    public static final RegistryObject<CaribouMossFeature> CARIBOU_MOSS =
            FEATURES.register("caribou_moss", CaribouMossFeature::new);
    public static final RegistryObject<HangingMossFeature> HANGING_MOSS =
            FEATURES.register("hanging_moss", HangingMossFeature::new);
    public static final RegistryObject<SwampReedsFeature> SWAMP_REEDS =
            FEATURES.register("swamp_reeds", SwampReedsFeature::new);
    public static final RegistryObject<SweetPeasFeature> SWEET_PEAS =
            FEATURES.register("sweet_peas", SweetPeasFeature::new);
}
