// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.data.conditions;

/**
 * Legacy Forge style config condition. On Fabric the equivalent resource condition is
 * {@link ConfigFlagManager.ConfigResourceCondition} which is registered as
 * {@code wild_reaches:config}; this record is kept as a small query helper.
 */
public record RecipeConfigCondition(String modid, String flag) {
    public boolean test() {
        return ConfigFlagManager.getFlag(modid, flag);
    }

    public static RecipeConfigCondition parse(String value) {
        String[] tokens = value.split(":", 2);
        if (tokens.length != 2) {
            throw new IllegalArgumentException("Invalid config flag '" + value + "', expected 'modid:flag'");
        }

        return new RecipeConfigCondition(tokens[0], tokens[1]);
    }

    @Override
    public String toString() {
        return "config_flag(\"" + modid + ":" + flag + "\")";
    }
}
