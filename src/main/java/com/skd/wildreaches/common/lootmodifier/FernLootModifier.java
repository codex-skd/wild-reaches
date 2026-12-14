// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.lootmodifier;

import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.core.registry.ModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/**
 * Port of the Forge global loot modifier: ferns can drop fiddleheads. Applied with Fabric's
 * LootTableEvents.MODIFY from {@link com.skd.wildreaches.core.registry.ModLootModifiers}.
 *
 * <p>Deviation from Forge: the original only added the fiddlehead when the generated loot was
 * empty (no shears output, no wheat seeds). A loot table builder cannot inspect the loot that
 * will be generated, so the extra drop is rolled independently with the same chance.
 */
public class FernLootModifier {
    public static final String NAME = "fern_fiddlehead";

    private static final ResourceLocation FERN = ResourceLocation.withDefaultNamespace("blocks/fern");
    private static final ResourceLocation LARGE_FERN = ResourceLocation.withDefaultNamespace("blocks/large_fern");

    public void modify(ResourceKey<LootTable> key, LootTable.Builder builder) {
        if (!key.location().equals(FERN) && !key.location().equals(LARGE_FERN)) {
            return;
        }

        float chance = WRServerConfig.fiddleheadDropChance.get().floatValue();
        if (chance <= 0.0F) {
            return;
        }

        LootPool.Builder pool = LootPool.lootPool()
                .add(LootItem.lootTableItem(ModItems.FIDDLEHEAD.asItem()))
                .conditionally(LootItemRandomChanceCondition.randomChance(chance).build());

        builder.pool(pool.build());
    }

    /**
     * Kept for parity with the Forge implementation; not used at runtime on Fabric.
     */
    public ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (generatedLoot.isEmpty() && context.getRandom().nextFloat() < WRServerConfig.fiddleheadDropChance.get()) {
            generatedLoot.add(ModItems.FIDDLEHEAD.makeStack());
        }
        return generatedLoot;
    }
}
