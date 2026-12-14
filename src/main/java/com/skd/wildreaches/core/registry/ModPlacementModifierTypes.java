// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.placement.HeightBiomeFilter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import com.skd.wildreaches.lib.registry.DeferredRegister;


public class ModPlacementModifierTypes {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.PLACEMENT_MODIFIER_TYPE);

    public static final Supplier<PlacementModifierType<HeightBiomeFilter>> HEIGHT_BIOME_FILTER =
            PLACEMENT_MODIFIER_TYPES.register("height_biome_filter", () -> new PlacementModifierType<HeightBiomeFilter>() {
                @Override
                public MapCodec<HeightBiomeFilter> codec() {
                    return HeightBiomeFilter.CODEC;
                }
            });
}
