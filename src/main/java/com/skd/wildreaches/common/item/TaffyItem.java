// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item;

import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.core.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

public class TaffyItem extends Item {
    private static final int DURATION = 30;
    private static final float HEAL_AMOUNT = 3.0F;

    public TaffyItem(Item.Properties properties) {
        super(properties);
    }

    @Nonnull
    @Override
    public ItemStack finishUsingItem(@Nonnull ItemStack stack, @Nonnull Level level, @Nonnull LivingEntity entityLiving) {
        if (!level.isClientSide() && entityLiving instanceof ServerPlayer player) {
            var effectHolder = ModEffects.STICKY_MOUTH.getHolder().orElseThrow();
            MobEffectInstance effect = player.getEffect(effectHolder);

            int amplifier = 0;
            int duration = DURATION * 20;
            if (effect != null) {
                amplifier = Math.min(effect.getAmplifier() + 1, 2);
                duration += effect.getDuration() / 2;
                player.removeEffectNoUpdate(effectHolder);
            }

            player.addEffect(new MobEffectInstance(effectHolder, duration, amplifier, false, false));
            player.heal(WRServerConfig.taffyHealingAmount.get().floatValue());
        }

        return super.finishUsingItem(stack, level, entityLiving);
    }
}
