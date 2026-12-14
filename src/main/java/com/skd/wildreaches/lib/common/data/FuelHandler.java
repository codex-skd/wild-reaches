// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;

@SuppressWarnings("unused")
public final class FuelHandler {
    private FuelHandler() {

    }

    public static void registerFuel(float itemsPerFuel, ItemLike... fuels) {
        for (ItemLike item : fuels) {
            FuelRegistry.INSTANCE.add(item, (int) (itemsPerFuel * 200));
        }
    }

    public static void init() {
        // Fuels are registered directly with the Fabric FuelRegistry as they are declared.
    }
}
