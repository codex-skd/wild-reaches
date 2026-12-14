// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.plant.SmallLilyPadBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BonemealHandler {
    private static final int MAX_LILYPAD_GROWING_DEPTH = 4;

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

    @SubscribeEvent
    public static void onBonemealUnderwater(BonemealEvent event) {
        if (!WRServerConfig.bonemealLilypadGrowing.get()) {
            return;
        }

        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        BlockPos pos = event.getPos();

        if (event.getBlock().getBlock() instanceof BonemealableBlock) {
            return;
        }

        Holder<Biome> biome = level.getBiome(pos);
        boolean isJungle = biome.is(BiomeTags.IS_JUNGLE);
        if (!isJungle && !biome.is(Tags.Biomes.IS_SWAMP)) {
            return;
        }

        if (!isInShallowWater(level, pos)) {
            return;
        }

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

        if (placed) {
            event.setResult(Result.ALLOW);
        }
    }
}
