// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class TIFlowerBlock extends FlowerBlock {
    public TIFlowerBlock(StewEffect stewEffect) {
        super(stewEffect.effect, stewEffect.seconds, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY));
    }

    public enum StewEffect {
        HUNGER(MobEffects.HUNGER, 10 * 20),
        WEAKNESS(MobEffects.WEAKNESS, 9 * 20),
        SLOWNESS(MobEffects.MOVEMENT_SLOWDOWN, 8 * 20),
        BLINDNESS(MobEffects.BLINDNESS, 8 * 20),
        POISON(MobEffects.POISON, 12 * 20),
        SATURATION(MobEffects.SATURATION, 6),
        SPEED(MobEffects.MOVEMENT_SPEED, 8 * 20),
        NIGHT_VISION(MobEffects.NIGHT_VISION, 5 * 20),
        REGENERATION(MobEffects.REGENERATION, 6 * 20),
        STRENGTH(MobEffects.DAMAGE_BOOST, 6 * 20),
        RESISTANCE(MobEffects.DAMAGE_RESISTANCE, 6 * 20),
        HASTE(MobEffects.DIG_SPEED, 10 * 20),
        JUMP_BOOST(MobEffects.JUMP, 6 * 20),
        INVISIBILITY(MobEffects.INVISIBILITY, 8 * 20);

        public final Holder<MobEffect> effect;
        public final float seconds;

        StewEffect(Holder<MobEffect> effect, int durationTicks) {
            this.effect = effect;
            this.seconds = effect.value().isInstantenous() ? durationTicks : durationTicks / 20.0F;
        }
    }
}
