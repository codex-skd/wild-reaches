// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.wildreaches.lib.registry.RegistryHelper;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AddLootModifier extends LootModifier {
    public static final String NAME = "add_loot";

    public static final MapCodec<AddLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(instance.group(
                    ResourceLocation.CODEC.fieldOf("loot_table").forGetter(AddLootModifier::getLootTable),
                    ItemStack.CODEC.listOf().fieldOf("items").forGetter(AddLootModifier::getItems)
            ))
            .apply(instance, AddLootModifier::new));

    private final ResourceLocation lootTable;
    private final List<ItemStack> items;

    public AddLootModifier(LootItemCondition[] conditions, ResourceLocation lootTable, List<ItemStack> items) {
        super(conditions);
        this.lootTable = lootTable;
        this.items = List.copyOf(items);
    }

    public ResourceLocation getLootTable() {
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
