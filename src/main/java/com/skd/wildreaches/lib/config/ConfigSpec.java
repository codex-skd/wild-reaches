// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Small, dependency free replacement for Forge's ForgeConfigSpec. It keeps the same builder
 * surface that the config options use and stores values under their dotted category path.
 * Values are persisted as JSON (see {@link ConfigFile}).
 */
@SuppressWarnings("unused")
public class ConfigSpec {
    private final Map<String, ConfigValue<?>> values = Maps.newLinkedHashMap();

    public Map<String, ConfigValue<?>> getValues() {
        return values;
    }

    public static class ConfigValue<T> {
        private final String path;
        private final T defaultValue;
        private T value;

        ConfigValue(String path, T defaultValue) {
            this.path = path;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public String getPath() {
            return path;
        }

        public T getDefault() {
            return defaultValue;
        }

        public T get() {
            return value == null ? defaultValue : value;
        }

        public void set(T newValue) {
            this.value = newValue;
        }

        @SuppressWarnings("unchecked")
        public void setRaw(Object raw) {
            if (raw == null) {
                return;
            }

            Object target = defaultValue;
            if (target instanceof Integer) {
                this.value = (T) Integer.valueOf(((Number) raw).intValue());
            } else if (target instanceof Double) {
                this.value = (T) Double.valueOf(((Number) raw).doubleValue());
            } else if (target instanceof Float) {
                this.value = (T) Float.valueOf(((Number) raw).floatValue());
            } else if (target instanceof Long) {
                this.value = (T) Long.valueOf(((Number) raw).longValue());
            } else if (target instanceof Boolean) {
                this.value = (T) Boolean.valueOf((Boolean) raw);
            } else if (target instanceof String) {
                this.value = (T) String.valueOf(raw);
            } else if (target instanceof Enum<?>) {
                Object[] constants = target.getClass().getEnumConstants();
                for (Object constant : constants) {
                    if (((Enum<?>) constant).name().equalsIgnoreCase(String.valueOf(raw))) {
                        this.value = (T) constant;
                        return;
                    }
                }
            } else if (target instanceof List<?> && raw instanceof List<?> rawList) {
                this.value = (T) Lists.newArrayList(rawList);
            } else if (target instanceof Map<?, ?> && raw instanceof Map<?, ?> rawMap) {
                this.value = (T) Maps.newLinkedHashMap(rawMap);
            }
        }
    }

    public static class Builder {
        private final ConfigSpec spec = new ConfigSpec();
        private final Deque<String> path = new ArrayDeque<>();

        public Builder comment(String... comments) {
            return this;
        }

        public Builder comment(List<String> comments) {
            return this;
        }

        public Builder push(String name) {
            path.addLast(name);
            return this;
        }

        public Builder pop() {
            path.removeLast();
            return this;
        }

        private String fullPath(String name) {
            if (path.isEmpty()) {
                return name;
            }

            return String.join(".", path) + "." + name;
        }

        public <T> ConfigValue<T> define(String name, T defaultValue) {
            ConfigValue<T> value = new ConfigValue<>(fullPath(name), defaultValue);
            spec.values.put(value.getPath(), value);
            return value;
        }

        public <T> ConfigValue<T> define(String name, T defaultValue, Predicate<Object> predicate) {
            return define(name, defaultValue);
        }

        public <T extends Number & Comparable<T>> ConfigValue<T> defineInRange(String name, T defaultValue, T min, T max) {
            return define(name, defaultValue);
        }

        public <E extends Enum<E>> ConfigValue<E> defineEnum(String name, E defaultValue, E... allowedValues) {
            return define(name, defaultValue);
        }

        @SuppressWarnings("unchecked")
        public <T> ConfigValue<List<? extends T>> defineList(String name, List<? extends T> defaultValue, Predicate<Object> validator) {
            return define(name, defaultValue);
        }

        public ConfigSpec build() {
            return spec;
        }
    }
}
