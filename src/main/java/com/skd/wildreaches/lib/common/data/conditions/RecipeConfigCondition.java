// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraftforge.common.crafting.conditions.ICondition;

public record RecipeConfigCondition(String modid, String flag) implements ICondition {
    public static final MapCodec<RecipeConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("config").forGetter(RecipeConfigCondition::serializedConfig)
    ).apply(instance, RecipeConfigCondition::parse));

    @Override
    public boolean test(IContext context, DynamicOps<?> ops) {
        return ConfigFlagManager.getFlag(modid, flag);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    public String toString() {
        return "config_flag(\"" + modid + ":" + flag + "\")";
    }

    private String serializedConfig() {
        return modid + ":" + flag;
    }

    private static RecipeConfigCondition parse(String value) {
        String[] tokens = value.split(":", 2);
        if (tokens.length != 2) {
            throw new IllegalArgumentException("Invalid config flag '" + value + "', expected 'modid:flag'");
        }

        return new RecipeConfigCondition(tokens[0], tokens[1]);
    }
}
