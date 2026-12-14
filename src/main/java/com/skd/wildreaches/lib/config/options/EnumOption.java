// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;

@SuppressWarnings("unused")
public final class EnumOption<E extends Enum<E>> extends BasicOption<E> {
    private final E[] allowedValues;

    private EnumOption(E defaultValue, E[] allowedValues) {
        super(defaultValue);
        this.allowedValues = allowedValues;
    }

    public static <E extends Enum<E>> EnumOption<E> of(E defaultValue, E[] allowedValues) {
        return new EnumOption<E>(defaultValue, allowedValues);
    }

    public void init(ModConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field, "Default: " + defaultValue.toString().toUpperCase())
                .defineEnum(getFieldName(field), defaultValue, allowedValues);
    }
}
