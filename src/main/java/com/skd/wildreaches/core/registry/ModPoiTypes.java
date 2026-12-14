// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;
import java.util.stream.Collectors;

public final class ModPoiTypes {
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(ForgeRegistries.POI_TYPES, WildReaches.MOD_ID);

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
