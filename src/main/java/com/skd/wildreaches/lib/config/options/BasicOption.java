// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import com.skd.wildreaches.lib.config.ConfigSpec;

import java.lang.reflect.Field;

@SuppressWarnings("unused")
public abstract class BasicOption<T> extends AbstractConfigOption<T, T> {
    protected final T defaultValue;
    protected ConfigSpec.ConfigValue<T> value;

    protected BasicOption(T defaultValue) {
        this.defaultValue = defaultValue;
    }

    public T get() {
        return value.get();
    }

    public void set(T newValue) {
        value.set(newValue);
    }

    public void init(ConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field).define(getFieldName(field), defaultValue);
    }
}
