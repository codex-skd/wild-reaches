// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import com.skd.wildreaches.lib.common.crafting.ShapelessRecipeMatcher;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

import org.jetbrains.annotations.NotNull;
import java.util.function.Predicate;

@SuppressWarnings("unused")
public final class CraftingUtil {
    public static ItemStack findItemInGrid(CraftingInput input, @NotNull Predicate<ItemStack> predicate) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && predicate.test(stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    public static ShapelessRecipeMatcher.Builder defineShapelessRecipe() {
        return new ShapelessRecipeMatcher.Builder();
    }
}
