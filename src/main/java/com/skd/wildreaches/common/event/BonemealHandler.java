// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.common.block.plant.SmallLilyPadBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Forge's BonemealEvent has no Fabric counterpart, so the interaction is intercepted before
 * vanilla bone meal processing.
 */
public final class BonemealHandler {
    private static final int MAX_LILYPAD_GROWING_DEPTH = 4;

    private BonemealHandler() {
    }

    public static void init() {
        UseBlockCallback.EVENT.register(BonemealHandler::onBonemealUnderwater);
    }

    private static boolean isInShallowWater(Level level, BlockPos pos) {
        if (level.getFluidState(pos.above()).getType() != Fluids.WATER) {
            return false;
        }

        for (int i = 2; i < MAX_LILYPAD_GROWING_DEPTH + 1; i++) {
            if (level.getFluidState(pos.above(i)).getType() != Fluids.WATER) {
                return level.isEmptyBlock(pos.above(i));
            }
        }

        return false;
    }

    private static void placeRandomLilyPad(Level level, BlockPos pos, boolean isJungle) {
        BlockState blockState;
        RandomSource random = level.getRandom();

        if (isJungle && WRConfig.Flora.lotus.get() && random.nextFloat() < 0.5F) {
            blockState = Util.getRandom(ModBlocks.LOTUSES, random).get().defaultBlockState();
        } else if (WRConfig.Flora.smallLilyPads.get() && random.nextFloat() < WRConfig.Flora.smallLilyPadChance.get()) {
            blockState = ModBlocks.SMALL_LILY_PAD.get().defaultBlockState().setValue(SmallLilyPadBlock.LILY_PADS, 1 + random.nextInt(4));
        } else {
            blockState = Blocks.LILY_PAD.defaultBlockState();
        }

        level.setBlockAndUpdate(pos, blockState);
    }

    private static InteractionResult onBonemealUnderwater(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (!WRServerConfig.bonemealLilypadGrowing.get()) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.BONE_MEAL)) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hit.getBlockPos();
        if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock) {
            return InteractionResult.PASS;
        }

        Holder<Biome> biome = level.getBiome(pos);
        boolean isJungle = biome.is(BiomeTags.IS_JUNGLE);
        if (!isJungle && !biome.is(ConventionalBiomeTags.IS_SWAMP)) {
            return InteractionResult.PASS;
        }

        if (!isInShallowWater(level, pos)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            RandomSource random = level.getRandom();
            boolean placed = false;
            for (int i = 0; i < 4; i++) {
                int x = random.nextInt(4) - random.nextInt(4);
                int y = random.nextInt(MAX_LILYPAD_GROWING_DEPTH) + 2;
                int z = random.nextInt(4) - random.nextInt(4);

                BlockPos lilypadPos = pos.offset(x, y, z);
                if (level.isEmptyBlock(lilypadPos) && level.getFluidState(lilypadPos.below()).getType() == Fluids.WATER) {
                    placeRandomLilyPad(level, lilypadPos, isJungle);
                    placed = true;
                }
            }

            if (!placed) {
                return InteractionResult.PASS;
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        15, 0.5D, 0.5D, 0.5D, 0.0D);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
