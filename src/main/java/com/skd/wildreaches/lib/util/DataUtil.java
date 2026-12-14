// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraftforge.event.GatherComponentsEvent;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class DataUtil {
    private static final Map<Item, ResourceKey<ContextIntProvider>> COMPOSTABLES = new IdentityHashMap<>();
    private static boolean compostListenerRegistered;

    public static void registerFlammable(Supplier<? extends Block> block, int flameOdds, int burnOdds) {
        ((FireBlock) Blocks.FIRE).setFlammable(block.get(), flameOdds, burnOdds);
    }

    public static void registerCompostable(ItemLike itemProvider, float value) {
        if (!compostListenerRegistered) {
            GatherComponentsEvent.Item.BUS.addListener(event -> {
                ResourceKey<ContextIntProvider> layers = COMPOSTABLES.get(event.getOwner());
                if (layers != null) {
                    event.register(DataComponents.COMPOSTABLE, new Compostable(layers));
                }
            });
            compostListenerRegistered = true;
        }

        COMPOSTABLES.put(itemProvider.asItem(), compostableProvider(value));
    }

    private static ResourceKey<ContextIntProvider> compostableProvider(float value) {
        if (value >= 1.0f) {
            return ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE;
        }
        if (value >= 0.85f) {
            return ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH;
        }
        if (value >= 0.65f) {
            return ContextIntProviders.COMPOSTABLE_MEDIUM;
        }
        if (value >= 0.5f) {
            return ContextIntProviders.COMPOSTABLE_LOW_MEDIUM;
        }
        return ContextIntProviders.COMPOSTABLE_LOW;
    }
}
