// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipeType<T extends Recipe<?>> implements RecipeType<T> {
    @Override
    public String toString() {
        return BuiltInRegistries.RECIPE_TYPE.getKey(this).toString();
    }
}
