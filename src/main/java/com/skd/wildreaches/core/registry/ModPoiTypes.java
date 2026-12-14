// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.wildreaches.lib.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import com.skd.wildreaches.lib.registry.RegistryObject;

import java.util.Set;
import java.util.stream.Collectors;

public final class ModPoiTypes {
    public static final DeferredRegister<PoiType> POI_TYPES = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.POINT_OF_INTEREST_TYPE);

    public static final RegistryObject<PoiType> BEEHIVE = POI_TYPES.register("beehive", ModPoiTypes::createBeehivePoiType);

    private ModPoiTypes() {
    }

    private static PoiType createBeehivePoiType() {
        Set<BlockState> states = ModWoodTypes.VALUES.stream()
                .flatMap(woodType -> woodType.BEEHIVE.get().getStateDefinition().getPossibleStates().stream())
                .collect(Collectors.toSet());
        return new PoiType(states, 0, 1);
    }
}
