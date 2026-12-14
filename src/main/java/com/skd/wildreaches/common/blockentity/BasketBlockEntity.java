// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.blockentity;

import com.skd.wildreaches.common.menu.BasketMenu;
import com.skd.wildreaches.common.menu.BasketStackHandler;
import com.skd.wildreaches.core.ModItemTags;
import com.skd.wildreaches.core.registry.ModBlockEntities;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.stream.IntStream;

public class BasketBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    private static final int[] SLOTS = IntStream.range(0, BasketMenu.SIZE).toArray();

    private final BasketStackHandler stackHandler = new BasketStackHandler();
    private Component customName = null;

    public BasketBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASKET.get(), pos, state);
        stackHandler.setOnContentsChanged(slot -> setChanged());
    }

    public void readFromStack(ItemStack stack) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(BasketMenu.SIZE, ItemStack.EMPTY);
            contents.copyInto(items);
            stackHandler.setContents(items);
        }

        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name != null) {
            customName = name;
        }
    }

    public ItemStack saveToStack() {
        ItemStack stack = ModBlocks.BASKET.makeStack();
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stackHandler.getContents()));

        if (customName != null) {
            stack.set(DataComponents.CUSTOM_NAME, customName);
        }

        return stack;
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);

        NonNullList<ItemStack> items = NonNullList.withSize(BasketMenu.SIZE, ItemStack.EMPTY);
        for (int i = 0; i < BasketMenu.SIZE; i++) {
            items.set(i, stackHandler.getStackInSlot(i));
        }

        ContainerHelper.saveAllItems(tag, items);

        if (customName != null) {
            tag.putString("CustomName", net.minecraft.network.chat.ComponentSerialization.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, customName).getOrThrow().toString());
        }
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);

        NonNullList<ItemStack> items = NonNullList.withSize(BasketMenu.SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        stackHandler.setContents(items);

        customName = parseCustomNameSafe(tag, "CustomName");
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stackHandler.getContents()));

        if (customName != null) {
            builder.set(DataComponents.CUSTOM_NAME, customName);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter input) {
        super.applyImplicitComponents(input);

        ItemContainerContents contents = input.get(DataComponents.CONTAINER);
        if (contents != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(BasketMenu.SIZE, ItemStack.EMPTY);
            contents.copyInto(items);
            stackHandler.setContents(items);
        }

        customName = input.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) return false;

        final double MAXIMUM_DISTANCE_SQ = 8.0 * 8.0;
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) < MAXIMUM_DISTANCE_SQ;
    }

    @NotNull
    @Override
    public Component getDisplayName() {
        return customName != null ? customName : Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new BasketMenu(id, playerInventory, stackHandler, level, worldPosition);
    }

    public void setCustomName(Component customName) {
        this.customName = customName;
    }

    @Override
    public int getContainerSize() {
        return stackHandler.getSlots();
    }

    @Override
    public boolean isEmpty() {
        return stackHandler.isEmpty();
    }

    @NotNull
    @Override
    public ItemStack getItem(int slot) {
        return stackHandler.getStackInSlot(slot);
    }

    @NotNull
    @Override
    public ItemStack removeItem(int slot, int amount) {
        return stackHandler.extractItem(slot, amount, false);
    }

    @NotNull
    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        int limit = stackHandler.getSlotLimit(slot);
        return stackHandler.extractItem(slot, limit, false);
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        stackHandler.setStackInSlot(slot, stack);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < stackHandler.getSlots(); i++) {
            stackHandler.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @NotNull
    @Override
    public int[] getSlotsForFace(@NotNull Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return stack.getItem().canFitInsideContainerItems() && stack.is(ModItemTags.BASKET_STORABLE);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        return true;
    }
}
