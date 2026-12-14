// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import org.jetbrains.annotations.NotNull;

public record LootConfigCondition(String modid, String flag) implements LootItemCondition {
    public static final MapCodec<LootConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("config").forGetter(LootConfigCondition::serializedConfig)
    ).apply(instance, LootConfigCondition::parse));

    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @NotNull
    @Override
    public LootItemConditionType getType() {
        return TYPE;
    }

    @Override
    public boolean test(LootContext lootContext) {
        return ConfigFlagManager.getFlag(modid, flag);
    }

    @Override
    public String toString() {
        return "config_flag(\"" + modid + ":" + flag + "\")";
    }

    private String serializedConfig() {
        return modid + ":" + flag;
    }

    private static LootConfigCondition parse(String value) {
        String[] tokens = value.split(":", 2);
        if (tokens.length != 2) {
            throw new IllegalArgumentException("Invalid config flag '" + value + "', expected 'modid:flag'");
        }

        return new LootConfigCondition(tokens[0], tokens[1]);
    }
}
