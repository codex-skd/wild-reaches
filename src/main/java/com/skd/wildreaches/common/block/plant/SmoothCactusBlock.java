// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.util.TriState;

public class SmoothCactusBlock extends CactusBlock {
    public SmoothCactusBlock() {
        super(Properties.ofFullCopy(Blocks.CACTUS));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (super.canSurvive(state, level, pos)) {
            return true;
        }
        BlockState below = level.getBlockState(pos.below());
        return (below.is(Blocks.CACTUS) || below.is(ModBlocks.SMOOTH_CACTUS.get())) && !level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction facing, BlockState plant) {
        return facing == Direction.UP && (plant.is(Blocks.CACTUS) || plant.is(this)) ? TriState.TRUE : TriState.FALSE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (CommonHooks.canCropGrow(level, pos, state, true) && random.nextInt(16) == 0) {
            level.setBlockAndUpdate(pos, Blocks.CACTUS.defaultBlockState().setValue(AGE, state.getValue(AGE)));
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entityIn) {
        //NO-OP
    }
}
