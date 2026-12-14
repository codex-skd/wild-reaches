// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.mixin;

import com.skd.wildreaches.common.event.StickyMouthEventHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces NeoForge's LivingEntityUseItemEvent.Start: the sticky mouth effect slows eating.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    protected int useItemRemaining;

    @Inject(method = "startUsingItem", at = @At("TAIL"))
    private void wildreaches$stickyMouth(InteractionHand hand, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            ItemStack useItem = player.getUseItem();
            if (!useItem.isEmpty()) {
                this.useItemRemaining = StickyMouthEventHandler.adjustUseDuration(player, useItem, this.useItemRemaining);
            }
        }
    }
}
