// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.integration.jei;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class WRJeiPlugin implements IModPlugin {
    private static final ResourceLocation RECIPE_ID = ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "jei/wreath");
    private static final Ingredient FLOWER_INGREDIENT = Ingredient.of(ItemTags.SMALL_FLOWERS);

    @Nonnull
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (WRConfig.Flora.wreath.get()) {
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('F', FLOWER_INGREDIENT), "FF", "FF");
            ItemStack output = ModItems.WREATH.makeStack();
            ShapedRecipe recipe = new ShapedRecipe("", CraftingBookCategory.MISC, pattern, output, false);
            RecipeHolder<CraftingRecipe> holder = new RecipeHolder<>(RECIPE_ID, recipe);
            registration.addRecipes(RecipeTypes.CRAFTING, List.of(holder));
        }
    }
}
