// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.common.lootmodifier.ChanceLootModifier;
import com.skd.wildreaches.common.lootmodifier.FernLootModifier;
import com.skd.wildreaches.common.lootmodifier.OakLeavesLootModifier;
import com.skd.wildreaches.lib.loot.AddLootModifier;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabric replacement for NeoForge's GLOBAL_LOOT_MODIFIER_SERIALIZERS plus the loot_modifiers data
 * files. Every modifier declared under data/wild_reaches/loot_modifiers is recreated here and
 * applied through LootTableEvents.MODIFY.
 */
public final class ModLootModifiers {
    public static final FernLootModifier FERN_FIDDLEHEAD = new FernLootModifier();
    public static final OakLeavesLootModifier REMOVE_OAK_APPLES = new OakLeavesLootModifier();

    private static final List<ChanceLootModifier> CHANCE_MODIFIERS = new ArrayList<>();
    private static final List<AddLootModifier> ADD_MODIFIERS = new ArrayList<>();

    private static boolean initialized;

    private ModLootModifiers() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        registerChance("simple_dungeon", ModItems.TAFFY.asItem(), 0.2F, 1, 4);
        registerChance("abandoned_mineshaft", ModItems.TAFFY.asItem(), 0.3F, 1, 4);
        registerChance("bastion_other", ModItems.TAFFY.asItem(), 0.12F, 1, 4);
        registerChance("desert_pyramid", ModItems.TAFFY.asItem(), 0.25F, 1, 4);
        registerChance("jungle_temple", ModItems.TAFFY.asItem(), 0.05F, 1, 4);
        registerChance("ruined_portal", ModItems.TAFFY.asItem(), 0.15F, 1, 4);
        registerChance("igloo_structure", ModItems.TAFFY.asItem(), 0.15F, 1, 4);
        registerChance("stronghold_corridor", ModItems.TAFFY.asItem(), 0.02F, 1, 4);
        registerChance("woodland_mansion", ModItems.TAFFY.asItem(), 0.2F, 1, 4);

        registerChance("simple_dungeon", ModItems.NOTCH_CARROT.asItem(), 0.02F, 1, 1);
        registerChance("abandoned_mineshaft", ModItems.NOTCH_CARROT.asItem(), 0.01F, 1, 1);
        registerChance("bastion_treasure", ModItems.NOTCH_CARROT.asItem(), 0.02F, 1, 1);
        registerChance("desert_pyramid", ModItems.NOTCH_CARROT.asItem(), 0.02F, 1, 1);
        registerChance("ruined_portal", ModItems.NOTCH_CARROT.asItem(), 0.01F, 1, 1);
        registerChance("woodland_mansion", ModItems.NOTCH_CARROT.asItem(), 0.02F, 1, 1);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            FERN_FIDDLEHEAD.modify(key, tableBuilder);
            REMOVE_OAK_APPLES.modify(key, tableBuilder);

            for (ChanceLootModifier modifier : CHANCE_MODIFIERS) {
                modifier.modify(key, tableBuilder);
            }

            for (AddLootModifier modifier : ADD_MODIFIERS) {
                modifier.modify(key, tableBuilder);
            }
        });
    }

    private static void registerChance(String chestTable, Item item, float chance, int min, int max) {
        CHANCE_MODIFIERS.add(new ChanceLootModifier(
                Identifier.withDefaultNamespace("chests/" + chestTable), item, chance, min, max));
    }
}
