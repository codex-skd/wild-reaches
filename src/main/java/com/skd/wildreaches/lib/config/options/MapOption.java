// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import com.google.common.collect.Maps;
import com.skd.wildreaches.lib.config.ConfigSpec;
import net.minecraft.util.Util;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Consumer;

@SuppressWarnings("unused")
public final class MapOption<TValue> extends BasicOption<Map<String, TValue>> {
    private MapOption(Map<String, TValue> defaultValue) {
        super(Maps.newTreeMap());
        this.defaultValue.putAll(defaultValue);
    }

    public static <TValue> MapOption<TValue> of(Map<String, TValue> defaultValue) {
        return new MapOption<TValue>(defaultValue);
    }

    public static <TValue> MapOption<TValue> of(Map<String, TValue> map, Consumer<Map<String, TValue>> initializer) {
        return of(Util.make(map, initializer));
    }

    public static <TValue> MapOption<TValue> of(Consumer<Map<String, TValue>> initializer) {
        return of(Util.make(Maps.newTreeMap(), initializer));
    }

    public static <TValue> MapOption<TValue> empty() {
        return of(Maps.newTreeMap());
    }

    public Map<String, TValue> getMap() {
        return get();
    }

    public TValue get(String key) {
        return get().get(key);
    }

    public boolean put(String key, TValue value) {
        return get().put(key, value) != null;
    }

    public boolean contains(String key) {
        return get().containsKey(key);
    }

    @Override
    public void init(ConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field).define(getFieldName(field), new java.util.TreeMap<>(defaultValue));
    }
}
