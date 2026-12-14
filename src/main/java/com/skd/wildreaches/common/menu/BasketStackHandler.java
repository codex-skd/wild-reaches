// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.menu;

import com.skd.wildreaches.core.ModItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class BasketStackHandler extends ItemStackHandler {
    private static final int SIZE = BasketMenu.SIZE;

    private Consumer<Integer> onContentsChanged = null;

    public BasketStackHandler() {
        super(SIZE);
    }

    @Override
    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        validateSlotIndex(slot);
        return !stack.isEmpty() && stack.getItem().canFitInsideContainerItems() && stack.is(ModItemTags.BASKET_STORABLE);
    }

    public NonNullList<ItemStack> getContents() {
        return stacks;
    }

    public void setContents(NonNullList<ItemStack> contents) {
        if (contents == null || contents.size() != SIZE) {
            throw new IllegalArgumentException("List is null or has invalid size");
        }

        for (int i = 0; i < SIZE; i++) {
            setStackInSlot(i, contents.get(i).copy());
        }
    }

    public boolean isEmpty() {
        for (int i = 0; i < SIZE; i++) {
            if (!getStackInSlot(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setOnContentsChanged(Consumer<Integer> onContentsChanged) {
        this.onContentsChanged = onContentsChanged;
    }

    @Override
    protected void onContentsChanged(int slot) {
        super.onContentsChanged(slot);
        if (onContentsChanged != null) {
            onContentsChanged.accept(slot);
        }
    }
}
