// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.registry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

@SuppressWarnings("unused")
public abstract class AbstractRecipe<T extends RecipeInput> implements Recipe<T> {
    protected AbstractRecipe() {
    }

    @Override
    public boolean matches(T input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(T input) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of();
    }

    @Override
    public abstract RecipeSerializer<? extends Recipe<T>> getSerializer();

    @Override
    public abstract RecipeType<? extends Recipe<T>> getType();
}
