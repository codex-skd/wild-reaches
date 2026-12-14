// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.integration.jei;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class WRJeiPlugin implements IModPlugin {
    private static final Identifier RECIPE_ID = Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "jei/wreath");

    @NotNull
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (WRConfig.Flora.wreath.get()) {
            List<Item> flowers = new ArrayList<>();
            for (Holder<Item> flower : BuiltInRegistries.ITEM.getTagOrEmpty(BlockItemTags.SMALL_FLOWERS.item())) {
                flowers.add(flower.value());
            }

            Ingredient flowerIngredient = Ingredient.of(flowers.toArray(Item[]::new));
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('F', flowerIngredient), "FF", "FF");
            ItemStack output = ModItems.WREATH.makeStack();
            ShapedRecipe recipe = new ShapedRecipe(
                    new Recipe.CommonInfo(true),
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                    pattern,
                    ItemStackTemplate.fromNonEmptyStack(output));
            RecipeHolder<CraftingRecipe> holder = new RecipeHolder<>(
                    ResourceKey.create(Registries.RECIPE, RECIPE_ID), recipe);
            registration.addRecipes(RecipeTypes.CRAFTING, List.of(holder));
        }
    }
}
