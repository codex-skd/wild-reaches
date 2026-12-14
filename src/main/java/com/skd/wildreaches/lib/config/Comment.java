// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Comment {
    String[] value();
}
