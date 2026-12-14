// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

@SuppressWarnings("unused")
public final class ListOption<T> extends BasicOption<List<? extends T>> {
    private final Predicate<T> validator;

    private ListOption(List<T> defaultValue, Predicate<T> validator) {
        super(ImmutableList.copyOf(defaultValue));
        this.validator = validator;
    }

    public static <T> ListOption<T> of(List<T> defaultValue, Predicate<T> validator) {
        return new ListOption<T>(defaultValue, validator);
    }

    public static <T> ListOption<T> of(List<T> defaultValue) {
        return of(defaultValue, Objects::nonNull);
    }

    @SafeVarargs
    public static <T> ListOption<T> of(T... defaultValues) {
        return of(Lists.newArrayList(defaultValues), Objects::nonNull);
    }

    public static <T> ListOption<T> empty(Predicate<T> validator) {
        return of(Lists.newArrayList(), validator);
    }

    public static <T> ListOption<T> empty() {
        return of(Lists.newArrayList());
    }

    @SuppressWarnings("unchecked")
    public void update(Consumer<List<T>> consumer) {
        List<? extends T> values = get();
        consumer.accept((List<T>) values);
        set(values);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void init(ModConfigSpec.Builder builder, Field field) {
        value = addComment(builder, field).defineList(getFieldName(field), defaultValue, (Predicate<Object>) validator);
    }
}
