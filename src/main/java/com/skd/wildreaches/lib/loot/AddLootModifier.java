// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.wildreaches.lib.registry.RegistryHelper;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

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

    public AddLootModifier(LootItemCondition[] conditions, Identifier lootTable, List<ItemStack> items) {
        super(conditions);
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
    protected ObjectArrayList<ItemStack> doApply(net.minecraft.world.level.storage.loot.LootTable table, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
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
        register(helper.getOrCreateRegistry(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS));
    }
}
