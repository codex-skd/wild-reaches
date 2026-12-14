// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.common.crafting;

import com.google.common.collect.Lists;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public final class ShapelessRecipeMatcher {
    @FunctionalInterface
    public interface StackPredicate extends Predicate<ItemStack> {

    }

    private final StackPredicate[] predicates;
    private final boolean[] matches;

    public ShapelessRecipeMatcher(@NotNull StackPredicate... predicates) {
        this.predicates = predicates;
        this.matches = new boolean[predicates.length];
        resetMatches();
    }

    private void resetMatches() {
        Arrays.fill(matches, false);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return predicates.length <= width * height;
    }

    public boolean matches(CraftingInput input, @NotNull Level level) {
        resetMatches();

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                boolean matchesAnything = false;

                for (int j = 0; j < predicates.length; j++) {
                    if (predicates[j].test(stack) && !matches[j]) {
                        matches[j] = true;
                        matchesAnything = true;
                        break;
                    }
                }

                if (!matchesAnything) return false;
            }
        }

        for (boolean match : matches) {
            if (!match) {
                return false;
            }
        }

        return true;
    }

    public static class Builder {
        private final List<StackPredicate> predicates = Lists.newArrayList();

        public Builder addIngredient(ItemLike item) {
            predicates.add(stack -> stack.is(item.asItem()));
            return this;
        }

        public Builder addIngredient(TagKey<Item> tag) {
            predicates.add(stack -> stack.is(tag));
            return this;
        }

        public Builder addIngredient(StackPredicate predicate) {
            predicates.add(predicate);
            return this;
        }

        public ShapelessRecipeMatcher build() {
            StackPredicate[] predicateArray = predicates.toArray(new StackPredicate[0]);
            return new ShapelessRecipeMatcher(predicateArray);
        }
    }
}
