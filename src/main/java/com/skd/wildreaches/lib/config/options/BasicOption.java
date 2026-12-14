// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;

@SuppressWarnings("unused")
public abstract class BasicOption<T> extends AbstractConfigOption<T, T> {
    protected final T defaultValue;
    protected ModConfigSpec.ConfigValue<T> value;

    protected BasicOption(T defaultValue) {
        this.defaultValue = defaultValue;
    }

    public T get() {
        return value.get();
    }

    public void set(T newValue) {
        value.set(newValue);
    }

    public void init(ModConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field).define(getFieldName(field), defaultValue);
    }
}
