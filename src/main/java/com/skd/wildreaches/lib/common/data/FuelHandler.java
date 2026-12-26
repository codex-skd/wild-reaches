// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data;

import com.google.common.collect.Maps;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;

import java.util.Map;

@SuppressWarnings("unused")
public final class FuelHandler {
    private static final Map<Item, Integer> FUELS = Maps.newHashMap();

    private FuelHandler() {

    }

    public static void registerListener() {
        MinecraftForge.EVENT_BUS.addListener(FuelHandler::getBurnTime);
    }

    public static void registerFuel(float itemsPerFuel, ItemLike... fuels) {
        for (ItemLike item : fuels) {
            FUELS.put(item.asItem(), (int) (itemsPerFuel * 200));
        }
    }

    public static void getBurnTime(FurnaceFuelBurnTimeEvent event) {
        Item item = event.getItemStack().getItem();
        Integer burnTime = FUELS.get(item);
        if (burnTime != null) {
            event.setBurnTime(burnTime);
        }
    }
}
