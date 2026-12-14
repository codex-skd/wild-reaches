// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item.block;

import com.skd.wildreaches.core.registry.ModParticles;
import com.skd.wildreaches.core.registry.ModSounds;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public class DandelionPuffItem extends BlockItem {
    public DandelionPuffItem(Block blockIn) {
        super(blockIn, new Item.Properties());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player playerIn, InteractionHand handIn) {
        ItemStack stack = playerIn.getItemInHand(handIn);
        playerIn.startUsingItem(handIn);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity player, ItemStack stack, int count) {
        RandomSource random = player.getRandom();
        Vec3 look = player.getLookAngle();

        level.playSound(player, player.blockPosition(), ModSounds.DANDELION_BLOW.get(),
                SoundSource.PLAYERS, 0.5f, random.nextFloat() * 0.4f + 0.8f);

        if (!level.isClientSide) {
            return;
        }

        SimpleParticleType particle = ModParticles.DANDELION_FLUFF.get();
        Vec3 particleOrigin = player.position().add(look).add(0, player.getEyeHeight(), 0);

        int n = random.nextInt(5) - 2;
        for (int i = 0; i < n; i++) {
            float dx = (random.nextFloat() - 0.5F) / 2;
            float dy = (random.nextFloat() - 0.5F) / 2;
            float dz = (random.nextFloat() - 0.5F) / 2;
            Vec3 pos = particleOrigin.add(dx, dy, dz);

            float speed = 2 + random.nextFloat() * 5;
            Vec3 direction = look.add(dx, dy, dz).normalize().scale(speed);
            level.addParticle(particle, pos.x, pos.y, pos.z, direction.x, direction.y, direction.z);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        finishUsingItem(stack, level, entityLiving);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        if (!level.isClientSide && entityLiving instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));

            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }

        return stack;
    }
}
