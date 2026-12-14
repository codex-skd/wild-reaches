// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

/**
 * Reproduces the Forge ForgeHooks.onCropsGrowPre/onCropsGrowPost hook used by the original mod to
 * add cactus/sugar cane height variation and cactus flowers. On Fabric the vanilla ticks are
 * intercepted from {@link com.skd.wildreaches.mixin.CactusBlockMixin} and
 * {@link com.skd.wildreaches.mixin.SugarCaneBlockMixin}; the cactus flower block calls back into
 * this class directly.
 */
public final class PlantGrowthHandler {
    private PlantGrowthHandler() {
    }

    public static void init() {
        // Mixin driven; nothing to register on the Fabric event bus.
    }

    public static boolean isCactus(BlockState state) {
        return state.is(Blocks.CACTUS) || state.getBlock() == ModBlocks.SMOOTH_CACTUS.get();
    }

    private static int getCactusHeight(Level level, BlockPos pos) {
        int height = 1;
        while (isCactus(level.getBlockState(pos.below(height)))) {
            height++;
        }

        return height;
    }

    private static int getCactusMaxHeight(BlockPos pos) {
        if (WRServerConfig.plantHeightVariation.get()) {
            return new Random(pos.asLong()).nextInt(3) + 2;
        }

        return 3;
    }

    private static void growCactus(Level level, BlockPos pos, BlockPos up) {
        BlockState cactus = Blocks.CACTUS.defaultBlockState();

        level.setBlock(pos, cactus, 4);
        level.setBlockAndUpdate(up, cactus);
        cactus.handleNeighborChanged(level, up, Blocks.CACTUS, pos, false);
    }

    private static boolean canGrowFlower(Level level, BlockPos pos, RandomSource random) {
        if (!WRConfig.Flora.cactusFlowers.get()) return false;
        return random.nextInt(120) == 0 && level.canSeeSkyFromBelowWater(pos);
    }

    private static void handleCactus(Level level, BlockPos pos, BlockState state, BlockPos up) {
        int height = getCactusHeight(level, pos);
        int maxHeight = getCactusMaxHeight(pos);
        int age = state.getValue(CactusBlock.AGE);
        RandomSource random = level.getRandom();

        if (level.isEmptyBlock(up)) {
            if (age == 15) {
                if (height < maxHeight) {
                    growCactus(level, pos, up);
                }
            } else if (canGrowFlower(level, pos, random)) {
                level.setBlockAndUpdate(up, ModBlocks.CACTUS_FLOWER.get().defaultBlockState());
            } else {
                level.setBlock(pos, state.setValue(CactusBlock.AGE, age + 1), 4);
            }
        } else if (level.getBlockState(up).getBlock() == ModBlocks.CACTUS_FLOWER.get()) {
            BlockPos up2 = up.above();
            if (level.isEmptyBlock(up2) && up2.getY() < 255 && height < maxHeight) {
                if (age == 15) {
                    growCactus(level, pos, up);
                    level.setBlockAndUpdate(up2, ModBlocks.CACTUS_FLOWER.get().defaultBlockState());
                } else {
                    level.setBlock(pos, state.setValue(CactusBlock.AGE, age + 1), 4);
                }
            }
        }
    }

    /** Called from CactusBlock#randomTick (was the Forge crop grow event at pos.above()). */
    public static void tickCactus(ServerLevel level, BlockPos pos, BlockState state) {
        handleCactus(level, pos, state, pos.above());
    }

    /** Called from CactusFlowerBlock#randomTick (was the Forge crop grow event at the flower pos). */
    public static void tickCactusFlower(ServerLevel level, BlockPos flowerPos, BlockState flowerState) {
        BlockPos cactusPos = flowerPos.below();
        BlockState cactusState = level.getBlockState(cactusPos);
        if (isCactus(cactusState) && level.isEmptyBlock(flowerPos.above())) {
            handleCactus(level, cactusPos, cactusState, flowerPos);
        }
    }

    private static int getReedHeight(Level level, BlockPos pos) {
        Block topBlock = level.getBlockState(pos).getBlock();

        int height = 1;
        while (level.getBlockState(pos.below(height)).getBlock() == topBlock) {
            height++;
        }

        return height;
    }

    private static void handleSugarCane(Level level, BlockPos pos, BlockState state, BlockPos up) {
        if (!level.isEmptyBlock(up)) {
            return;
        }

        if (getReedHeight(level, pos) >= new Random(pos.asLong()).nextInt(3) + 2) {
            return;
        }

        int age = state.getValue(SugarCaneBlock.AGE);
        if (age == 15) {
            level.setBlockAndUpdate(up, state.getBlock().defaultBlockState());
            level.setBlock(pos, state.setValue(SugarCaneBlock.AGE, 0), 4);
        } else {
            level.setBlock(pos, state.setValue(SugarCaneBlock.AGE, age + 1), 4);
        }
    }

    /** Called from SugarCaneBlock#randomTick when height variation is enabled. */
    public static void tickSugarCane(ServerLevel level, BlockPos pos, BlockState state) {
        handleSugarCane(level, pos, state, pos.above());
    }
}
