package com.skd.wildreaches.common.lootmodifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class ChanceLootModifier extends LootModifier {
    public static final String NAME = "add_loot_chance";

    public static final MapCodec<ChanceLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(instance.group(
                    ResourceLocation.CODEC.fieldOf("loot_table").forGetter(ChanceLootModifier::getLootTable),
                    ItemStack.CODEC.fieldOf("item").forGetter(ChanceLootModifier::getItem),
                    Codec.FLOAT.fieldOf("chance").forGetter(ChanceLootModifier::getChance),
                    Codec.INT.optionalFieldOf("count_min", 1).forGetter(ChanceLootModifier::getCountMin),
                    Codec.INT.optionalFieldOf("count_max", 1).forGetter(ChanceLootModifier::getCountMax)
            ))
            .apply(instance, ChanceLootModifier::new));

    private final ResourceLocation lootTable;
    private final ItemStack item;
    private final float chance;
    private final int countMin;
    private final int countMax;

    public ChanceLootModifier(LootItemCondition[] conditions, ResourceLocation lootTable, ItemStack item,
                              float chance, int countMin, int countMax) {
        super(conditions);
        this.lootTable = lootTable;
        this.item = item;
        this.chance = chance;
        this.countMin = countMin;
        this.countMax = countMax;
    }

    public ResourceLocation getLootTable() {
        return lootTable;
    }

    public ItemStack getItem() {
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

        ItemStack stack = item.copy();
        stack.setCount(Mth.nextInt(context.getRandom(), countMin, countMax));
        generatedLoot.add(stack);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
