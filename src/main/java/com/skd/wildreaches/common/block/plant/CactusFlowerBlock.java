// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.common.event.PlantGrowthHandler;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

public class CactusFlowerBlock extends BushBlock {
    public CactusFlowerBlock() {
        this(BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).setId(BlockEntry.currentId()).randomTicks());
    }

    public CactusFlowerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<BushBlock> codec() {
        return simpleCodec(CactusFlowerBlock::new);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.CACTUS) || state.getBlock() == ModBlocks.SMOOTH_CACTUS.get();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos down = pos.below();
        return mayPlaceOn(level.getBlockState(down), level, down);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        if (PlantGrowthHandler.isCactus(below) && level.isEmptyBlock(pos.above())) {
            CommonHooks.canCropGrow(level, pos, below, true);
        }
    }
}
