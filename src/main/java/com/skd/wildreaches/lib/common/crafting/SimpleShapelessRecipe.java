// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;

public abstract class SimpleShapelessRecipe extends CustomRecipe {
    protected SimpleShapelessRecipe(CraftingBookCategory category) {
        super(category);
    }

    protected SimpleShapelessRecipe(ResourceLocation id) {
        this(CraftingBookCategory.MISC);
    }

    protected abstract ShapelessRecipeMatcher getMatcher();

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return getMatcher().canCraftInDimensions(width, height);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean matches(CraftingInput input, Level level) {
        return getMatcher().matches(input, level);
    }

    public static <T extends SimpleShapelessRecipe> RecipeSerializer<T> createSerializer(SimpleCraftingRecipeSerializer.Factory<T> factory) {
        return new SimpleCraftingRecipeSerializer<>(factory);
    }
}
