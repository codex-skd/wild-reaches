// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.menu;

import com.skd.wildreaches.core.ModItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;

public class BasketStackHandler implements Container {
    private static final int SIZE = BasketMenu.SIZE;

    private final NonNullList<ItemStack> stacks;
    private Consumer<Integer> onContentsChanged = null;

    public BasketStackHandler() {
        this(SIZE);
    }

    public BasketStackHandler(int size) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    public int getSlots() {
        return stacks.size();
    }

    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        stacks.set(slot, stack);
        setChanged(slot);
    }

    public int getSlotLimit(int slot) {
        return 64;
    }

    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().canFitInsideContainerItems() && stack.is(ModItemTags.BASKET_STORABLE);
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack)) {
            return stack;
        }

        ItemStack existing = getStackInSlot(slot);
        int limit = Math.min(getSlotLimit(slot), stack.getMaxStackSize());

        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(existing, stack)) {
                return stack;
            }

            limit -= existing.getCount();
        }

        if (limit <= 0) {
            return stack;
        }

        int inserted = Math.min(limit, stack.getCount());
        if (!simulate) {
            if (existing.isEmpty()) {
                setStackInSlot(slot, stack.copyWithCount(inserted));
            } else {
                existing.grow(inserted);
                setChanged(slot);
            }
        }

        ItemStack remainder = stack.copy();
        remainder.shrink(inserted);
        return remainder;
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack existing = getStackInSlot(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int extracted = Math.min(amount, existing.getCount());
        ItemStack result = existing.copyWithCount(extracted);
        if (!simulate) {
            if (extracted >= existing.getCount()) {
                setStackInSlot(slot, ItemStack.EMPTY);
            } else {
                existing.shrink(extracted);
                setChanged(slot);
            }
        }

        return result;
    }

    public NonNullList<ItemStack> getContents() {
        return stacks;
    }

    public void setContents(NonNullList<ItemStack> contents) {
        if (contents == null || contents.size() != getSlots()) {
            throw new IllegalArgumentException("List is null or has invalid size");
        }

        for (int i = 0; i < getSlots(); i++) {
            stacks.set(i, contents.get(i).copy());
        }
    }

    public boolean isEmpty() {
        for (int i = 0; i < getSlots(); i++) {
            if (!getStackInSlot(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setOnContentsChanged(Consumer<Integer> onContentsChanged) {
        this.onContentsChanged = onContentsChanged;
    }

    private void setChanged(int slot) {
        if (onContentsChanged != null) {
            onContentsChanged.accept(slot);
        }
    }

    // Container

    @Override
    public int getContainerSize() {
        return getSlots();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return getStackInSlot(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return extractItem(slot, amount, false);
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack existing = getStackInSlot(slot);
        setStackInSlot(slot, ItemStack.EMPTY);
        return existing;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        setStackInSlot(slot, stack);
    }

    @Override
    public void setChanged() {
        setChanged(-1);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return isItemValid(slot, stack);
    }

    @Override
    public void clearContent() {
        stacks.clear();
    }
}
