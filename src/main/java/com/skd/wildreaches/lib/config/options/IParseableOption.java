// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config.options;

@SuppressWarnings("unused")
public interface IParseableOption {
    void initValue();

    void invalidate();
}
