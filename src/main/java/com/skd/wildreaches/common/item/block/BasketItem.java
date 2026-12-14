// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item.block;

import com.skd.wildreaches.common.menu.BasketMenu;
import com.skd.wildreaches.common.menu.BasketStackHandler;
import com.skd.wildreaches.core.ModItemTags;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BasketItem extends BlockItem {
    public BasketItem(Block block) {
        super(block, new Item.Properties().stacksTo(1));
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, playerEntity) -> new BasketMenu(id, inventory, getStackHandler(stack), stack),
                    stack.getHoverName()
            ));
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack basket, ItemStack stack, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
            if (!stack.isEmpty() && stack.getItem().canFitInsideContainerItems() && stack.is(ModItemTags.BASKET_STORABLE)) {
                BasketStackHandler stackHandler = getStackHandler(basket);

                if (insertItemStacked(stackHandler, stack.copy(), true).getCount() < stack.getCount()) {
                    ItemStack remainingStack = insertItemStacked(stackHandler, stack.copy(), false);
                    stack.setCount(remainingStack.getCount());
                    saveStackHandler(basket, stackHandler);

                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    public static BasketStackHandler getStackHandler(ItemStack basketStack) {
        BasketStackHandler stackHandler = new BasketStackHandler();

        ItemContainerContents contents = basketStack.get(DataComponents.CONTAINER);
        if (contents != null) {
            contents.copyInto(stackHandler.getContents());
        }

        return stackHandler;
    }

    public static void saveStackHandler(ItemStack basketStack, BasketStackHandler stackHandler) {
        basketStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stackHandler.getContents()));
    }

    private static ItemStack insertItemStacked(BasketStackHandler stackHandler, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < stackHandler.getSlots() && !remaining.isEmpty(); i++) {
            remaining = stackHandler.insertItem(i, remaining, simulate);
        }

        return remaining;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        BasketStackHandler stackHandler = getStackHandler(stack);
        if (stackHandler.isEmpty()) {
            return Optional.empty();
        }

        List<ItemStack> contents = new ArrayList<>();
        for (int i = 0; i < stackHandler.getSlots(); i++) {
            contents.add(stackHandler.getStackInSlot(i).copy());
        }
        return Optional.of(new BasketTooltipComponent(contents));
    }

    public static ItemStack getBasketInHand(Player player) {
        if (player.getMainHandItem().getItem() == ModBlocks.BASKET.asItem()) {
            return player.getMainHandItem();
        }

        if (player.getOffhandItem().getItem() == ModBlocks.BASKET.asItem()) {
            return player.getOffhandItem();
        }

        return null;
    }
}
