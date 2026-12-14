package com.skd.wildreaches.common.lootmodifier;

import com.skd.wildreaches.lib.loot.AddLootModifier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Port of the NeoForge global loot modifier of the same name: adds an item to a specific loot
 * table with a fixed chance. Implemented with Fabric's LootTableEvents.MODIFY, see
 * {@link com.skd.wildreaches.core.registry.ModLootModifiers}.
 */
public class ChanceLootModifier {
    public static final String NAME = "add_loot_chance";

    private final Identifier lootTable;
    private final Item item;
    private final float chance;
    private final int countMin;
    private final int countMax;

    public ChanceLootModifier(Identifier lootTable, Item item, float chance, int countMin, int countMax) {
        this.lootTable = lootTable;
        this.item = item;
        this.chance = chance;
        this.countMin = countMin;
        this.countMax = countMax;
    }

    public Identifier getLootTable() {
        return lootTable;
    }

    public Item getItem() {
        return item;
    }

    public float getChance() {
        return chance;
    }

    public int getCountMin() {
        return countMin;
    }

    public int getCountMax() {
        return countMax;
    }

    /**
     * Server-side equivalent of {@code doApply}: called while the loot table is being built.
     */
    public void modify(ResourceKey<LootTable> key, LootTable.Builder builder) {
        if (!key.identifier().equals(lootTable)) {
            return;
        }

        LootPool.Builder pool = LootPool.lootPool()
                .add(LootItem.lootTableItem(item))
                .when(LootItemRandomChanceCondition.randomChance(chance));

        if (countMin != countMax) {
            pool.apply(SetItemCountFunction.setCount(ContextIntProviders.between(countMin, countMax)));
        }

        builder.withPool(pool);
    }

    /**
     * Kept for parity with the NeoForge implementation; not used at runtime on Fabric.
     */
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (context.getRandom().nextFloat() >= chance) {
            return generatedLoot;
        }

        ItemStack stack = new ItemStack(item);
        stack.setCount(Mth.nextInt(context.getRandom(), countMin, countMax));
        generatedLoot.add(stack);
        return generatedLoot;
    }

    /** Shared helper used by {@link AddLootModifier}. */
    public static LootPool.Builder itemPool(ItemStack stack) {
        return LootPool.lootPool().add(LootItem.lootTableItem(stack.getItem()));
    }
}
