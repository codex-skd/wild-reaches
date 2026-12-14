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
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class DataUtil {
    private static final Map<Item, ResourceKey<ContextIntProvider>> COMPOSTABLES = new IdentityHashMap<>();

    public static void registerFlammable(Supplier<? extends Block> block, int flameOdds, int burnOdds) {
        ((FireBlock) Blocks.FIRE).setFlammable(block.get(), flameOdds, burnOdds);
    }

    public static void registerCompostable(ItemLike itemProvider, float value) {
        COMPOSTABLES.put(itemProvider.asItem(), compostableProvider(value));
    }

    public static void applyCompostables(ModifyDefaultComponentsEvent event) {
        COMPOSTABLES.forEach((item, layers) ->
                event.modify(item, (builder, registries, owningItem) ->
                        builder.set(DataComponents.COMPOSTABLE, new Compostable(layers))));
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
