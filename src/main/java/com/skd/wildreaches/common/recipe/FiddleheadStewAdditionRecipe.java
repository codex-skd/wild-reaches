// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.recipe;

import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;

public class FiddleheadStewAdditionRecipe extends CustomRecipe {
    public static final FiddleheadStewAdditionRecipe INSTANCE = new FiddleheadStewAdditionRecipe();

    public FiddleheadStewAdditionRecipe() {
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        int stews = 0;
        int fiddleheads = 0;
        int total = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            total++;
            if (stack.is(Items.SUSPICIOUS_STEW)) {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                if (data != null && data.copyTag().contains("fiddlehead")) {
                    return false;
                }
                stews++;
            } else if (stack.is(ModItems.FIDDLEHEAD.get())) {
                fiddleheads++;
            } else {
                return false;
            }
        }

        return total == 2 && stews == 1 && fiddleheads == 1;
    }

    @NotNull
    @Override
    public ItemStack assemble(@NotNull CraftingInput input) {
        ItemStack stew = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.is(Items.SUSPICIOUS_STEW)) {
                stew = stack.copy();
                break;
            }
        }
        if (stew == null) {
            return new ItemStack(Items.SUSPICIOUS_STEW);
        }

        SuspiciousStewEffects effects = stew.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
        if (effects != null) {
            List<SuspiciousStewEffects.Entry> entries = new ArrayList<>();
            for (SuspiciousStewEffects.Entry entry : effects.effects()) {
                float multiplier = entry.effect().value().isBeneficial() ? 2.0f : 0.5f;
                entries.add(new SuspiciousStewEffects.Entry(entry.effect(), Math.max((int) (entry.duration() * multiplier), 1)));
            }
            stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(entries));
        }

        CustomData.update(DataComponents.CUSTOM_DATA, stew, tag -> tag.putByte("fiddlehead", (byte) 1));
        return stew;
    }

    @NotNull
    @Override
    public RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> getSerializer() {
        return ModRecipes.FIDDLEHEAD_STEW_ADDITION.get();
    }
}
