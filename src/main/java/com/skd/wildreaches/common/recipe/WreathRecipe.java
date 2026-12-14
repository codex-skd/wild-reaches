// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.recipe;

import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WreathRecipe extends CustomRecipe {
    public static final Map<Item, DyeItem> FLOWER_TO_DYE_MAP = new ConcurrentHashMap<>();
    private static volatile boolean mapBuilt = false;

    public WreathRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static void buildFlowerToDyeMap(RecipeManager recipeManager, RegistryAccess registryAccess) {
        if (recipeManager == null) {
            return;
        }
        FLOWER_TO_DYE_MAP.clear();
        for (RecipeHolder<?> holder : recipeManager.getAllRecipesFor(RecipeType.CRAFTING)) {
            var recipe = holder.value();
            var ingredients = recipe.getIngredients();
            if (ingredients.size() != 1) {
                continue;
            }
            for (ItemStack input : ingredients.get(0).getItems()) {
                if (!input.is(ItemTags.SMALL_FLOWERS)) {
                    continue;
                }
                ItemStack output = recipe.getResultItem(registryAccess);
                if (output.getItem() instanceof DyeItem dyeItem) {
                    FLOWER_TO_DYE_MAP.put(input.getItem(), dyeItem);
                }
            }
        }
        mapBuilt = true;
    }

    public static void ensureMap(Level level) {
        if (!mapBuilt && level != null) {
            try {
                buildFlowerToDyeMap(level.getRecipeManager(), level.registryAccess());
            } catch (Exception ignored) {
                // fall back to white dye per flower
            }
        }
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        ensureMap(level);
        int numFlowers = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(ItemTags.SMALL_FLOWERS)) {
                numFlowers++;
            } else if (!stack.isEmpty()) {
                return false;
            }
        }

        if (numFlowers == 4) {
            for (int row = 0; row < input.height() - 1; row++) {
                for (int col = 0; col < input.width() - 1; col++) {
                    int i = row * input.width() + col;
                    if (!input.getItem(i).isEmpty()) {
                        return !input.getItem(i + 1).isEmpty()
                                && !input.getItem(i + input.width()).isEmpty()
                                && !input.getItem(i + input.width() + 1).isEmpty();
                    }
                }
            }
        }

        return false;
    }

    @NotNull
    @Override
    public ItemStack assemble(@NotNull CraftingInput input, @NotNull HolderLookup.Provider registries) {
        List<DyeItem> dyes = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                DyeItem dye = FLOWER_TO_DYE_MAP.getOrDefault(stack.getItem(), (DyeItem) Items.WHITE_DYE);
                dyes.add(dye);
            }
        }

        ItemStack output = DyedItemColor.applyDyes(ModItems.WREATH.makeStack(), dyes);
        DyedItemColor color = output.get(DataComponents.DYED_COLOR);
        if (color != null) {
            output.set(DataComponents.DYED_COLOR, color.withTooltip(false));
        }
        return output;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 && height >= 2;
    }

    @NotNull
    @Override
    public ItemStack getResultItem(@NotNull HolderLookup.Provider registries) {
        return ModItems.WREATH.makeStack();
    }

    @NotNull
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.WREATH.get();
    }
}
