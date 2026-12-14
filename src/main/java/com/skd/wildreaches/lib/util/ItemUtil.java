// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

@SuppressWarnings("unused")
public final class ItemUtil {
    public static Block getBlockFromItem(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof BlockItem blockItem) {
            return blockItem.getBlock();
        }

        throw new IllegalArgumentException(item + " is not a block item!");
    }

    public static void damageHeldItem(Player player, InteractionHand hand) {
        damageHeldItem(player, hand, 1);
    }

    public static void damageHeldItem(Player player, InteractionHand hand, int amount) {
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        player.getItemInHand(hand).hurtAndBreak(amount, player, slot);
    }

    public static void damageEquippedItem(Player player, EquipmentSlot slot) {
        damageEquippedItem(player, slot, 1);
    }

    public static void damageEquippedItem(Player player, EquipmentSlot slot, int amount) {
        player.getItemBySlot(slot).hurtAndBreak(amount, player, slot);
    }

    public static void giveStackToPlayer(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }

    public static void giveStackToPlayer(Player player, ItemStack stack, InteractionHand hand) {
        if (player.getItemInHand(hand).isEmpty()) {
            player.setItemInHand(hand, stack);
        } else {
            giveStackToPlayer(player, stack);
        }
    }
}
