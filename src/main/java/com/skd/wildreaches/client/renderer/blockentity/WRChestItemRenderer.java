// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.blockentity;

/**
 * Custom chest item rendering is now defined by item model definitions (batch 2); the
 * old BlockEntityWithoutLevelRenderer hook no longer exists in Minecraft 26.1.
 */
public final class WRChestItemRenderer {
    public static final WRChestItemRenderer INSTANCE = new WRChestItemRenderer();

    private WRChestItemRenderer() {
    }
}
