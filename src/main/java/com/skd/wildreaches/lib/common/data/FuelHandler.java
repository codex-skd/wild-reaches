// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data;

import com.google.common.collect.Maps;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import java.util.Map;

@SuppressWarnings("unused")
public final class FuelHandler {
    private static final Map<Item, Integer> FUELS = Maps.newHashMap();

    private FuelHandler() {

    }

    public static void registerFuel(float itemsPerFuel, ItemLike... fuels) {
        for (ItemLike item : fuels) {
            FUELS.put(item.asItem(), (int) (itemsPerFuel * 200));
        }
    }

    /**
     * Minecraft 26.x stores fuel values as the {@code cooking_fuel} default component. Fabric
     * exposes the hook for modifying default components through {@link DefaultItemComponentEvents}.
     */
    public static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> FUELS.forEach((item, burnTime) ->
                context.modify(item, builder -> builder.set(DataComponents.COOKING_FUEL,
                        new CookingFuel(new ResolvableInt.Constant(burnTime), new ResolvableFloat.Constant(1.0F))))));
    }
}
