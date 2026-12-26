// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlantGrowthHandler {
    private static final ThreadLocal<Boolean> HANDLING = ThreadLocal.withInitial(() -> false);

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
            if (ForgeHooks.onCropsGrowPre(level, up, state, true)) {
                if (age == 15) {
                    if (height < maxHeight) {
                        growCactus(level, pos, up);
                    }
                } else if (canGrowFlower(level, pos, random)) {
                    level.setBlockAndUpdate(up, ModBlocks.CACTUS_FLOWER.get().defaultBlockState());
                } else {
                    level.setBlock(pos, state.setValue(CactusBlock.AGE, age + 1), 4);
                }

                ForgeHooks.onCropsGrowPost(level, pos, state);
            }
        } else if (level.getBlockState(up).getBlock() == ModBlocks.CACTUS_FLOWER.get()) {
            if (ForgeHooks.onCropsGrowPre(level, up, state, true)) {
                BlockPos up2 = up.above();
                if (level.isEmptyBlock(up2) && up2.getY() < 255 && height < maxHeight) {
                    if (age == 15) {
                        growCactus(level, pos, up);
                        level.setBlockAndUpdate(up2, ModBlocks.CACTUS_FLOWER.get().defaultBlockState());
                    } else {
                        level.setBlock(pos, state.setValue(CactusBlock.AGE, age + 1), 4);
                    }
                }

                ForgeHooks.onCropsGrowPost(level, pos, state);
            }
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
        if (getReedHeight(level, pos) >= new Random(pos.asLong()).nextInt(3) + 2) {
            return;
        }

        if (ForgeHooks.onCropsGrowPre(level, up, state, true)) {
            int age = state.getValue(SugarCaneBlock.AGE);
            if (age == 15) {
                level.setBlockAndUpdate(up, state.getBlock().defaultBlockState());
                level.setBlock(pos, state.setValue(SugarCaneBlock.AGE, 0), 4);
            } else {
                level.setBlock(pos, state.setValue(SugarCaneBlock.AGE, age + 1), 4);
            }
        }
    }

    @SubscribeEvent
    public static void onCropGrowPre(BlockEvent.CropGrowEvent.Pre event) {
        if (HANDLING.get()) {
            return;
        }

        if (!(event.getLevel() instanceof Level level) || level.isClientSide) {
            return;
        }

        BlockPos up = event.getPos();
        BlockState belowState = level.getBlockState(up.below());

        if (isCactus(belowState)) {
            boolean upWasEmpty = level.isEmptyBlock(up);
            HANDLING.set(true);
            try {
                handleCactus(level, up.below(), belowState, up);
                if (upWasEmpty) {
                    event.setResult(Event.Result.DENY);
                }
            } finally {
                HANDLING.set(false);
            }
            return;
        }

        if (belowState.getBlock() instanceof SugarCaneBlock && WRServerConfig.plantHeightVariation.get()) {
            HANDLING.set(true);
            try {
                handleSugarCane(level, up.below(), belowState, up);
                event.setResult(Event.Result.DENY);
            } finally {
                HANDLING.set(false);
            }
        }
    }
}
