// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.lootmodifier.ChanceLootModifier;
import com.skd.wildreaches.common.lootmodifier.FernLootModifier;
import com.skd.wildreaches.common.lootmodifier.OakLeavesLootModifier;
import com.skd.wildreaches.lib.loot.AddLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;



public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS);

    static {
        AddLootModifier.register(WildReaches.REGISTRY_HELPER);
    }

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> FERN_FIDDLEHEAD =
            LOOT_MODIFIERS.register(FernLootModifier.NAME, () -> FernLootModifier.CODEC);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> REMOVE_OAK_APPLES =
            LOOT_MODIFIERS.register(OakLeavesLootModifier.NAME, () -> OakLeavesLootModifier.CODEC);

    public static final Supplier<MapCodec<? extends IGlobalLootModifier>> ADD_LOOT_CHANCE =
            LOOT_MODIFIERS.register(ChanceLootModifier.NAME, () -> ChanceLootModifier.CODEC);

    public static void init() {
        // classloading
    }
}
