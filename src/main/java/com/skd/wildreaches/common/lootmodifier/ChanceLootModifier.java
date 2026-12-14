package com.skd.wildreaches.common.lootmodifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class ChanceLootModifier extends LootModifier {
    public static final String NAME = "add_loot_chance";

    // Item + count only: ItemStack.CODEC fails while loot modifiers load, before item components are bound.
    private static final Codec<ItemData> ITEM_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(ItemData::item),
            Codec.INT.optionalFieldOf("count", 1).forGetter(ItemData::count)
    ).apply(instance, ItemData::new));

    public record ItemData(Item item, int count) {
    }

    public static final MapCodec<ChanceLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(instance.group(
                    Identifier.CODEC.fieldOf("loot_table").forGetter(ChanceLootModifier::getLootTable),
                    ITEM_CODEC.fieldOf("item").forGetter(ChanceLootModifier::getItem),
                    Codec.FLOAT.fieldOf("chance").forGetter(ChanceLootModifier::getChance),
                    Codec.INT.optionalFieldOf("count_min", 1).forGetter(ChanceLootModifier::getCountMin),
                    Codec.INT.optionalFieldOf("count_max", 1).forGetter(ChanceLootModifier::getCountMax)
            ))
            .apply(instance, ChanceLootModifier::new));

    private final Identifier lootTable;
    private final ItemData item;
    private final float chance;
    private final int countMin;
    private final int countMax;

    public ChanceLootModifier(Optional<Holder<LootItemCondition>> conditions, int priority, Identifier lootTable, ItemData item,
                              float chance, int countMin, int countMax) {
        super(conditions, priority);
        this.lootTable = lootTable;
        this.item = item;
        this.chance = chance;
        this.countMin = countMin;
        this.countMax = countMax;
    }

    public Identifier getLootTable() {
        return lootTable;
    }

    public ItemData getItem() {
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

    @NotNull
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!lootTable.equals(context.getQueriedLootTableId())) {
            return generatedLoot;
        }
        if (context.getRandom().nextFloat() >= chance) {
            return generatedLoot;
        }

        ItemStack stack = new ItemStack(item.item());
        stack.setCount(Mth.nextInt(context.getRandom(), countMin, countMax));
        generatedLoot.add(stack);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
