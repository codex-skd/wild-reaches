// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.reflect.Field;
import java.util.function.Function;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class ParseableOption<T> extends AbstractConfigOption<T, String> implements IParseableOption {
    private ForgeConfigSpec.ConfigValue<String> stringValue;
    private final String defaultValue;
    private final Function<String, T> parser;
    private T value;
    private boolean initialized = false;

    private ParseableOption(String defaultValue, Function<String, T> parser) {
        this.defaultValue = defaultValue;
        this.parser = parser;
    }

    public static <T> ParseableOption<T> of(String defaultValue, Function<String, T> parser) {
        return new ParseableOption<T>(defaultValue, parser);
    }

    public static ParseableOption<Class<?>> ofClass(String defaultValue) {
        return of(defaultValue, ParseableOption::getClassOrNull);
    }

    public static ParseableOption<Pattern> ofRegex(String defaultValue) {
        return of(defaultValue, Pattern::compile);
    }

    @Deprecated
    public static <T> ParseableOption<T> ofRegistryItem(Registry<T> registry, Identifier defaultId) {
        return of(defaultId.toString(), id -> {
            Identifier key = Identifier.tryParse(id);
            if (key != null) {
                net.minecraft.resources.ResourceKey<T> resourceKey = net.minecraft.resources.ResourceKey.create(
                        (net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>>) registry.key(), key);
                if (registry.containsKey(resourceKey)) {
                    return registry.getValue(resourceKey);
                }
            }

            net.minecraft.resources.ResourceKey<T> defaultKey = net.minecraft.resources.ResourceKey.create(
                    (net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>>) registry.key(), defaultId);
            return registry.containsKey(defaultKey) ? registry.getValue(defaultKey) : null;
        });
    }

    @Override
    public T get() {
        if (!initialized) {
            initValue();
        }

        return value;
    }

    private T getDefault() {
        String defaultString = stringValue.get();
        return parser.apply(defaultString);
    }

    @Override
    public void set(String newValue) {
        stringValue.set(newValue);
        invalidate();
    }

    @Override
    public void init(ForgeConfigSpec.Builder builder, Field field) {
        stringValue = addComment(builder, field, "Default: " + defaultValue).define(getFieldName(field), defaultValue);
    }

    @Override
    public void invalidate() {
        value = null;
        initialized = false;
    }

    @Override
    public void initValue() {
        initialized = true;

        String currentValue = this.stringValue.get();
        value = parser.apply(currentValue);
        if (value == null) value = getDefault();
    }

    private static Class<?> getClassOrNull(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }
}
