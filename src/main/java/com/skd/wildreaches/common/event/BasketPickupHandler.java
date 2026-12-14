// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.common.item.block.BasketItem;
import com.skd.wildreaches.common.menu.BasketStackHandler;
import com.skd.wildreaches.core.ModItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Automatic basket pickup. Fabric has no equivalent of Forge's EntityItemPickupEvent, so the
 * vanilla decision point is hooked from {@link com.skd.wildreaches.mixin.ItemEntityMixin}.
 */
public final class BasketPickupHandler {
    private BasketPickupHandler() {
    }

    public static void init() {
        // Mixin driven; nothing to register on the Fabric event bus.
    }

    public static boolean tryPickup(ItemEntity itemEntity, Player player) {
        if (player.isSpectator()) {
            return false;
        }

        ItemStack stack = itemEntity.getItem().copy();
        ItemStack basket = BasketItem.getBasketInHand(player);

        if (basket == null || stack.isEmpty() || !stack.getItem().canFitInsideContainerItems() || !stack.is(ModItemTags.BASKET_STORABLE)) {
            return false;
        }

        BasketStackHandler stackHandler = BasketItem.getStackHandler(basket);
        ItemStack remainingStack = insertItemStacked(stackHandler, stack, false);

        int numPickedUp = stack.getCount() - remainingStack.getCount();
        if (numPickedUp <= 0) {
            return false;
        }

        BasketItem.saveStackHandler(basket, stackHandler);
        itemEntity.getItem().shrink(numPickedUp);

        if (!itemEntity.isSilent()) {
            itemEntity.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    ((itemEntity.level().getRandom().nextFloat() - itemEntity.level().getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }

        player.take(itemEntity, numPickedUp);
        player.containerMenu.broadcastChanges();

        return true;
    }

    private static ItemStack insertItemStacked(BasketStackHandler stackHandler, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < stackHandler.getSlots() && !remaining.isEmpty(); i++) {
            remaining = stackHandler.insertItem(i, remaining, simulate);
        }

        return remaining;
    }
}
