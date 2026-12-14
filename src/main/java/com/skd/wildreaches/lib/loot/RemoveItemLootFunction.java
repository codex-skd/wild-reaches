// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.loot;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

/**
 * Loot function that strips a single item type from generated loot. Fabric's
 * LootTableEvents.MODIFY exposes loot table functions, and vanilla's function decoration drops
 * empty results, which is exactly what Forge's RemoveLootModifier did.
 */
public class RemoveItemLootFunction implements LootItemFunction {
    private final Item removedItem;

    public RemoveItemLootFunction(Item removedItem) {
        this.removedItem = removedItem;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        return stack.is(removedItem) ? ItemStack.EMPTY : stack;
    }

    @Override
    public LootItemFunctionType<? extends LootItemFunction> getType() {
        // Never serialised back to disk; the function only lives in memory for this loot table.
        return null;
    }
}
