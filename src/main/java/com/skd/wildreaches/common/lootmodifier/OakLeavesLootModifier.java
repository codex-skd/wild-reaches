// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.lootmodifier;

import com.skd.wildreaches.lib.loot.RemoveItemLootFunction;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Port of the Forge global loot modifier: oak leaves no longer drop apples. Applied with
 * Fabric's LootTableEvents.MODIFY from {@link com.skd.wildreaches.core.registry.ModLootModifiers}.
 */
public class OakLeavesLootModifier {
    public static final String NAME = "remove_oak_apples";

    private static final ResourceLocation OAK_LEAVES = ResourceLocation.withDefaultNamespace("blocks/oak_leaves");
    private static final RemoveItemLootFunction REMOVE_APPLES = new RemoveItemLootFunction(Items.APPLE);

    public void modify(ResourceKey<LootTable> key, LootTable.Builder builder) {
        if (key.location().equals(OAK_LEAVES)) {
            builder.apply(REMOVE_APPLES);
        }
    }

    /**
     * Kept for parity with the Forge implementation; not used at runtime on Fabric.
     */
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        generatedLoot.removeIf(stack -> stack.is(Items.APPLE));
        return generatedLoot;
    }
}
