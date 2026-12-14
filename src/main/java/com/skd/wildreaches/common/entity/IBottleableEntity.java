// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity;

import net.minecraft.world.item.Item;

public interface IBottleableEntity {
    Item getBottledItem();

    default void onReleasedFromBottle() {

    }

    boolean isFromBottle();

    void setFromBottle(boolean fromBottle);
}
