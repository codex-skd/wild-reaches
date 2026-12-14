// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.loot;

import com.skd.wildreaches.common.lootmodifier.ChanceLootModifier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;

/**
 * Port of Cuneiform's AddLootModifier: unconditionally adds a list of items to a loot table.
 * Implemented with Fabric's LootTableEvents.MODIFY (no GLOBAL_LOOT_MODIFIER_SERIALIZERS registry
 * on Fabric).
 */
public class AddLootModifier {
    public static final String NAME = "add_loot";

    private final Identifier lootTable;
    private final List<ItemStack> items;

    public AddLootModifier(Identifier lootTable, List<ItemStack> items) {
        this.lootTable = lootTable;
        this.items = List.copyOf(items);
    }

    public Identifier getLootTable() {
        return lootTable;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public void modify(ResourceKey<LootTable> key, LootTable.Builder builder) {
        if (!key.identifier().equals(lootTable)) {
            return;
        }

        for (ItemStack item : items) {
            LootPool.Builder pool = ChanceLootModifier.itemPool(item);
            builder.withPool(pool);
        }
    }

    /**
     * Kept for parity with the NeoForge implementation; not used at runtime on Fabric.
     */
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        for (ItemStack item : items) {
            generatedLoot.add(item.copy());
        }

        return generatedLoot;
    }
}
