// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

import com.skd.wildreaches.lib.config.Comment;
import com.skd.wildreaches.lib.config.Name;
import com.skd.wildreaches.lib.util.StringUtil;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.lang.reflect.Field;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public abstract class AbstractConfigOption<TGet, TSet> implements Supplier<TGet> {
    @Override
    public abstract TGet get();

    public abstract void set(TSet newValue);

    public abstract void init(ModConfigSpec.Builder builder, Field field);

    protected final ModConfigSpec.Builder addComment(ModConfigSpec.Builder builder, Field field, String... additionalComments) {
        Comment comment = field.getAnnotation(Comment.class);
        if (comment != null) {
            String[] comments;
            if (additionalComments.length > 0) {
                String[] declared = comment.value();
                comments = new String[declared.length + additionalComments.length];
                System.arraycopy(declared, 0, comments, 0, declared.length);
                System.arraycopy(additionalComments, 0, comments, declared.length, additionalComments.length);
            } else {
                comments = comment.value();
            }

            return builder.comment(comments);
        }

        return additionalComments.length > 0 ? builder.comment(additionalComments) : builder;
    }

    protected final String getFieldName(Field field) {
        Name name = field.getAnnotation(Name.class);
        if (name != null) return name.value();
        return StringUtil.splitCamelCase(field.getName());
    }
}
