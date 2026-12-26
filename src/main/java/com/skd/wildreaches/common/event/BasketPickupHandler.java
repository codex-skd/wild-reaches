// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.item.block.BasketItem;
import com.skd.wildreaches.common.menu.BasketStackHandler;
import com.skd.wildreaches.core.ModItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BasketPickupHandler {
    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        if (event.isCanceled() || event.getResult() == Event.Result.ALLOW) {
            return;
        }

        ItemEntity itemEntity = event.getItem();
        ItemStack stack = itemEntity.getItem().copy();
        Player player = event.getEntity();
        ItemStack basket = BasketItem.getBasketInHand(player);

        if (basket == null || stack.isEmpty() || !stack.getItem().canFitInsideContainerItems() || !stack.is(ModItemTags.BASKET_STORABLE)) {
            return;
        }

        BasketStackHandler stackHandler = BasketItem.getStackHandler(basket);
        ItemStack remainingStack = ItemHandlerHelper.insertItemStacked(stackHandler, stack, false);

        int numPickedUp = stack.getCount() - remainingStack.getCount();
        if (numPickedUp <= 0) {
            return;
        }

        BasketItem.saveStackHandler(basket, stackHandler);
        event.setCanceled(true);
        itemEntity.getItem().shrink(numPickedUp);

        if (!itemEntity.isSilent()) {
            itemEntity.level().playSound(player, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    ((itemEntity.level().getRandom().nextFloat() - itemEntity.level().getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }

        player.take(itemEntity, numPickedUp);
        player.containerMenu.broadcastChanges();
    }
}
