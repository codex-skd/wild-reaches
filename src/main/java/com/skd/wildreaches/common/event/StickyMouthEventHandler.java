// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.core.registry.ModEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge's LivingEntityUseItemEvent.Start has no Fabric counterpart; the duration is adjusted
 * from {@link com.skd.wildreaches.mixin.LivingEntityMixin} after vanilla starts using the item.
 */
public final class StickyMouthEventHandler {
    private StickyMouthEventHandler() {
    }

    public static void init() {
        // Mixin driven; nothing to register on the Fabric event bus.
    }

    public static int adjustUseDuration(Player player, ItemStack stack, int duration) {
        if (stack.get(DataComponents.FOOD) == null) {
            return duration;
        }

        MobEffectInstance effect = player.getEffect(ModEffects.STICKY_MOUTH.getHolder());
        if (effect != null) {
            int multiplier = 2 << effect.getAmplifier();
            return duration * multiplier;
        }

        return duration;
    }
}
