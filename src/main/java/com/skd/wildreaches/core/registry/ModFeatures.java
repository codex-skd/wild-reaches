// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.feature.CactusFlowerFeature;
import com.skd.wildreaches.common.world.feature.CaribouMossFeature;
import com.skd.wildreaches.common.world.feature.HangingMossFeature;
import com.skd.wildreaches.common.world.feature.SwampReedsFeature;
import com.skd.wildreaches.common.world.feature.SweetPeasFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.skd.wildreaches.lib.registry.DeferredRegister;


public class ModFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.FEATURE_TYPE);

    public static final Supplier<MapCodec<CactusFlowerFeature>> CACTUS_FLOWERS =
            FEATURES.register("cactus_flowers", () -> CactusFlowerFeature.CODEC);
    public static final Supplier<MapCodec<CaribouMossFeature>> CARIBOU_MOSS =
            FEATURES.register("caribou_moss", () -> CaribouMossFeature.CODEC);
    public static final Supplier<MapCodec<HangingMossFeature>> HANGING_MOSS =
            FEATURES.register("hanging_moss", () -> HangingMossFeature.CODEC);
    public static final Supplier<MapCodec<SwampReedsFeature>> SWAMP_REEDS =
            FEATURES.register("swamp_reeds", () -> SwampReedsFeature.CODEC);
    public static final Supplier<MapCodec<SweetPeasFeature>> SWEET_PEAS =
            FEATURES.register("sweet_peas", () -> SweetPeasFeature.CODEC);
}
