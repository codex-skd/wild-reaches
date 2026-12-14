// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data;

import com.google.common.collect.Maps;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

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

    public static void applyFuels(ModifyDefaultComponentsEvent event) {
        FUELS.forEach((item, burnTime) ->
                event.modify(item, (builder, registries, owningItem) ->
                        builder.set(DataComponents.COOKING_FUEL,
                                new CookingFuel(new ResolvableInt.Constant(burnTime), new ResolvableFloat.Constant(1.0F)))));
    }
}
