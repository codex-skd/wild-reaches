// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;

@SuppressWarnings({"unused"})
public final class BooleanOption extends BasicOption<Boolean> {
    private final String configFlag;

    private BooleanOption(boolean defaultValue, String configFlag) {
        super(defaultValue);
        this.configFlag = configFlag;
    }

    public static BooleanOption of(boolean defaultValue) {
        return of(defaultValue, null);
    }

    public static BooleanOption of(boolean defaultValue, String configFlag) {
        return new BooleanOption(defaultValue, configFlag);
    }

    public boolean hasFlag() {
        return configFlag != null;
    }

    public String getConfigFlag() {
        return configFlag;
    }

    public void init(ModConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field, "Default: " + defaultValue).define(getFieldName(field), defaultValue);
    }
}
