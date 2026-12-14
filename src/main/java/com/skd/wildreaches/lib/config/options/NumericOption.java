// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;

public abstract class NumericOption<T extends Number> extends BasicOption<T> {
    protected T min;
    protected T max;

    protected NumericOption(T defaultValue) {
        super(defaultValue);
    }

    protected NumericOption(T defaultValue, T min, T max) {
        super(defaultValue);
        this.min = min;
        this.max = max;
    }

    protected abstract ModConfigSpec.ConfigValue<T> defineRange(ModConfigSpec.Builder builder, String name);

    @Override
    public void init(ModConfigSpec.Builder builder, Field field) {
        String name = getFieldName(field);

        builder = addComment(builder, field, "Default: " + defaultValue);
        if (min != null && max != null) {
            value = defineRange(builder, name);
        } else {
            value = builder.define(name, defaultValue);
        }
    }
}
