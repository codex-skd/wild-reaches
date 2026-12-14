// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.loot;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.wildreaches.lib.registry.RegistryHelper;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

import java.util.List;

public class AddLootModifier extends LootModifier {
    public static final String NAME = "add_loot";

    public static final MapCodec<AddLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(instance.group(
                    Identifier.CODEC.fieldOf("loot_table").forGetter(AddLootModifier::getLootTable),
                    ItemStack.CODEC.listOf().fieldOf("items").forGetter(AddLootModifier::getItems)
            ))
            .apply(instance, AddLootModifier::new));

    private final Identifier lootTable;
    private final List<ItemStack> items;

    public AddLootModifier(Optional<Holder<LootItemCondition>> conditions, int priority, Identifier lootTable, List<ItemStack> items) {
        super(conditions, priority);
        this.lootTable = lootTable;
        this.items = List.copyOf(items);
    }

    public Identifier getLootTable() {
        return lootTable;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    @NotNull
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!lootTable.equals(context.getQueriedLootTableId())) {
            return generatedLoot;
        }

        for (ItemStack item : items) {
            generatedLoot.add(item.copy());
        }

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    public static void register(DeferredRegister<MapCodec<? extends IGlobalLootModifier>> registry) {
        registry.register(NAME, () -> CODEC);
    }

    public static void register(RegistryHelper helper) {
        register(helper.getOrCreateRegistry(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS));
    }
}
