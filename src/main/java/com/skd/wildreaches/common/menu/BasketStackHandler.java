// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.menu;

import com.skd.wildreaches.core.ModItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class BasketStackHandler extends ItemStacksResourceHandler {
    private static final int SIZE = BasketMenu.SIZE;

    private Consumer<Integer> onContentsChanged = null;

    public BasketStackHandler() {
        super(SIZE);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return !resource.isEmpty()
                && resource.test(stack -> stack.getItem().canFitInsideContainerItems() && stack.is(ModItemTags.BASKET_STORABLE));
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
            if (!getResource(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setOnContentsChanged(Consumer<Integer> onContentsChanged) {
        this.onContentsChanged = onContentsChanged;
    }

    @Override
    protected void onContentsChanged(int slot, @Nonnull ItemStack stack) {
        super.onContentsChanged(slot, stack);
        if (onContentsChanged != null) {
            onContentsChanged.accept(slot);
        }
    }

    public int getSlots() {
        return size();
    }

    public ItemStack getStackInSlot(int slot) {
        return ItemUtil.getStack(this, slot);
    }

    public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
        set(slot, ItemResource.of(stack), stack.getCount());
    }

    public int getSlotLimit(int slot) {
        return getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemResource resource = getResource(slot);
        if (resource.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }

        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = extract(slot, resource, amount, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return resource.toStack(extracted);
        }
    }
}
