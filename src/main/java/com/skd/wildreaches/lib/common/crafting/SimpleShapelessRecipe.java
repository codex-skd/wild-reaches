// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public abstract class SimpleShapelessRecipe extends CustomRecipe {
    private final CraftingBookCategory category;

    protected SimpleShapelessRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    protected abstract ShapelessRecipeMatcher getMatcher();

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return getMatcher().matches(input, level);
    }

    public static <T extends SimpleShapelessRecipe> RecipeSerializer<T> createSerializer(java.util.function.Supplier<T> factory) {
        return new RecipeSerializer<>(MapCodec.unit(factory), StreamCodec.unit(factory.get()));
    }
}
