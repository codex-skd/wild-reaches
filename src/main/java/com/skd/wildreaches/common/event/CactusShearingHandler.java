// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;

public final class CactusShearingHandler {
    private CactusShearingHandler() {
    }

    public static void init() {
        UseBlockCallback.EVENT.register(CactusShearingHandler::onRightClickBlock);
    }

    // Shearing a cactus turns it into a smooth cactus and drops cactus needles (originally CactusBlockMixin#use)
    private static InteractionResult onRightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (!WRConfig.Tools.blowpipe.get()) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hit.getBlockPos();
        if (!level.getBlockState(pos).is(Blocks.CACTUS)) {
            return InteractionResult.PASS;
        }

        ItemStack shears = player.getItemInHand(hand);
        if (!shears.is(ConventionalItemTags.SHEARS_TOOLS)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, ModBlocks.SMOOTH_CACTUS.get().defaultBlockState());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.5F, 1.0F);
            Block.popResource(level, pos.relative(hit.getDirection()), new ItemStack(ModItems.CACTUS_NEEDLE.get(), 1 + level.random.nextInt(2)));
            shears.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }

        return InteractionResult.SUCCESS;
    }
}
