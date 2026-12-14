// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.common.entity.IBottleableEntity;
import com.skd.wildreaches.common.item.BottledEntityItem;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public final class EntityBottlingHandler {
    private EntityBottlingHandler() {
    }

    public static void init() {
        UseEntityCallback.EVENT.register(EntityBottlingHandler::onPlayerInteractWithEntity);
    }

    private static InteractionResult onPlayerInteractWithEntity(Player player, Level level, InteractionHand hand, Entity entity, EntityHitResult hitResult) {
        if (!(entity instanceof LivingEntity living)
                || !(living instanceof IBottleableEntity bottleable)
                || !living.isAlive()) {
            return InteractionResult.PASS;
        }

        ItemStack heldStack = player.getItemInHand(hand);
        if (!heldStack.is(Items.GLASS_BOTTLE)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            heldStack.shrink(1);

            ItemStack bottle = new ItemStack(bottleable.getBottledItem());
            if (living.hasCustomName()) {
                bottle.set(DataComponents.CUSTOM_NAME, living.getCustomName());
            }

            BottledEntityItem.setBottledEntity(bottle, living);
            living.discard();

            level.playSound(player, entity.blockPosition(), SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.NEUTRAL, 1.0F, 1.0F);
            player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));

            if (heldStack.isEmpty()) {
                player.setItemInHand(hand, bottle);
            } else if (!player.getInventory().add(bottle)) {
                player.drop(bottle, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        }

        return InteractionResult.CONSUME;
    }
}
