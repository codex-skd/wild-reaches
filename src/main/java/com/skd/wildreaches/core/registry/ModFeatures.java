// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.feature.CactusFlowerFeature;
import com.skd.wildreaches.common.world.feature.CaribouMossFeature;
import com.skd.wildreaches.common.world.feature.HangingMossFeature;
import com.skd.wildreaches.common.world.feature.SwampReedsFeature;
import com.skd.wildreaches.common.world.feature.SweetPeasFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, WildReaches.MOD_ID);

    public static final RegistryObject<MapCodec<CactusFlowerFeature>> CACTUS_FLOWERS =
            FEATURES.register("cactus_flowers", () -> CactusFlowerFeature.CODEC);
    public static final RegistryObject<MapCodec<CaribouMossFeature>> CARIBOU_MOSS =
            FEATURES.register("caribou_moss", () -> CaribouMossFeature.CODEC);
    public static final RegistryObject<MapCodec<HangingMossFeature>> HANGING_MOSS =
            FEATURES.register("hanging_moss", () -> HangingMossFeature.CODEC);
    public static final RegistryObject<MapCodec<SwampReedsFeature>> SWAMP_REEDS =
            FEATURES.register("swamp_reeds", () -> SwampReedsFeature.CODEC);
    public static final RegistryObject<MapCodec<SweetPeasFeature>> SWEET_PEAS =
            FEATURES.register("sweet_peas", () -> SweetPeasFeature.CODEC);
}
