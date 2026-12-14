// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.menu;

import com.mojang.logging.LogUtils;
import com.skd.wildreaches.common.blockentity.BasketBlockEntity;
import com.skd.wildreaches.common.item.block.BasketItem;
import com.skd.wildreaches.core.registry.ModMenus;
import com.skd.wildreaches.lib.util.ContainerUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.Logger;

import org.jetbrains.annotations.NotNull;

public class BasketMenu extends AbstractContainerMenu {
    public static final int WIDTH = 3;
    public static final int HEIGHT = 3;
    public static final int SIZE = WIDTH * HEIGHT;

    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_HEIGHT = 3;
    private static final int PLAYER_INVENTORY_WIDTH = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_WIDTH * PLAYER_INVENTORY_HEIGHT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;

    private static final int PLAYER_INVENTORY_X = 8;
    private static final int BASKET_INVENTORY_X = PLAYER_INVENTORY_X + 18 * 3;
    private static final int BASKET_INVENTORY_Y = 18;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final IUseContext useContext;

    public BasketMenu(int windowId, Inventory playerInventory, BasketStackHandler stackHandler, ItemStack stack) {
        this(windowId, playerInventory, stackHandler, new IUseContext.Item(stack), true);
    }

    public BasketMenu(int windowId, Inventory playerInventory, BasketStackHandler stackHandler, Level level, BlockPos pos) {
        this(windowId, playerInventory, stackHandler, new IUseContext.Block(level, pos), false);
    }

    public BasketMenu(int windowId, Inventory playerInventory) {
        this(windowId, playerInventory, new BasketStackHandler(), new IUseContext.Item(ItemStack.EMPTY), false);
    }

    private BasketMenu(int windowId, Inventory playerInventory, BasketStackHandler stackHandler, IUseContext useContext, boolean fromItem) {
        super(ModMenus.BASKET.get(), windowId);
        this.useContext = useContext;

        if (fromItem && useContext instanceof IUseContext.Item itemContext) {
            stackHandler.setOnContentsChanged(slot -> BasketItem.saveStackHandler(itemContext.heldStack(), stackHandler));
        }

        ContainerUtil.addHotbarAndInventorySlots(this, playerInventory);
        ContainerUtil.addContainerSlots(this, stackHandler, BASKET_INVENTORY_X, BASKET_INVENTORY_Y, WIDTH, HEIGHT);
    }

    @NotNull
    @Override
    public ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();

        if (index < VANILLA_SLOT_COUNT) {
            if (!moveItemStackTo(sourceStack, VANILLA_SLOT_COUNT, VANILLA_SLOT_COUNT + SIZE, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < VANILLA_SLOT_COUNT + SIZE) {
            if (!moveItemStackTo(sourceStack, 0, VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            LOGGER.warn("Invalid slot index:" + index);
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        sourceSlot.onTake(player, sourceStack);
        return sourceStack.copy();
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return useContext.canInteractWith(player);
    }

    private interface IUseContext {
        boolean canInteractWith(@NotNull Player player);

        record Block(Level level, BlockPos pos) implements IUseContext {
            @Override
            public boolean canInteractWith(@NotNull Player player) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof BasketBlockEntity basket) {
                    return basket.stillValid(player);
                }

                return false;
            }
        }

        record Item(ItemStack heldStack) implements IUseContext {
            @Override
            public boolean canInteractWith(@NotNull Player player) {
                ItemStack main = player.getMainHandItem();
                ItemStack off = player.getOffhandItem();
                return !main.isEmpty() && main == heldStack || !off.isEmpty() && off == heldStack;
            }
        }
    }
}
