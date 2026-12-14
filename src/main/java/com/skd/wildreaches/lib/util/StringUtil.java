// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import org.apache.commons.lang3.StringUtils;

@SuppressWarnings("unused")
public final class StringUtil {
    public static String splitCamelCase(String string) {
        String[] words = StringUtils.splitByCharacterTypeCamelCase(string);
        if (words.length > 0) {
            words[0] = StringUtils.capitalize(words[0]);
        }

        return StringUtils.join(words, ' ');
    }
}
