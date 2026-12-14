// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.mixin;

import com.skd.wildreaches.common.event.BasketPickupHandler;
import com.skd.wildreaches.common.item.block.CaltropsItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces two NeoForge patches on ItemEntity:
 * <ul>
 *   <li>EntityItemPickupEvent: before vanilla adds a dropped stack to the player inventory, try
 *       to put it into a basket held in either hand.</li>
 *   <li>IItemExtension#onEntityItemUpdate: caltrops place themselves when the item entity
 *       lands.</li>
 * </ul>
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(
            method = "playerTouch",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"
            ),
            cancellable = true
    )
    private void wildreaches$basketPickup(Player player, CallbackInfo ci) {
        if (BasketPickupHandler.tryPickup((ItemEntity) (Object) this, player)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void wildreaches$caltrops(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (!self.level().isClientSide() && self.getItem().getItem() instanceof CaltropsItem caltrops) {
            if (caltrops.onEntityItemUpdate(self.getItem(), self) && self.getItem().isEmpty()) {
                self.discard();
            }
        }
    }
}
