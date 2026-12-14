// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data;

import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.world.level.ItemLike;

@SuppressWarnings("unused")
public final class FuelHandler {
    private FuelHandler() {

    }

    public static void registerFuel(float itemsPerFuel, ItemLike... fuels) {
        FuelValueEvents.BUILD.register((builder, context) -> {
            int burnTime = (int) (itemsPerFuel * context.baseSmeltTime());
            for (ItemLike item : fuels) {
                builder.add(item, burnTime);
            }
        });
    }

    public static void init() {
        // Fuels are registered directly with the Fabric FuelValueEvents as they are declared.
    }
}
