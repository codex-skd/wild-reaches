// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core;

import com.skd.wildreaches.WildReaches;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModItemTags {
    public static final TagKey<Item> BASKET_STORABLE = ItemTags.create(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "basket_storable"));

    private ModItemTags() {
    }
}
