// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.fruit;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.function.Supplier;

public class FruitLeavesBlock extends TintedParticleLeavesBlock implements BonemealableBlock {
    private final Supplier<BlockState> fruitState;
    private final int growthChance;

    public FruitLeavesBlock(BlockBehaviour.Properties properties, Supplier<BlockState> fruitState, int growthChance) {
        super(0.005F, properties);
        this.fruitState = fruitState;
        this.growthChance = growthChance;
    }

    @Override
    public MapCodec<? extends TintedParticleLeavesBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(PERSISTENT);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos down = pos.below();
        BlockState fruit = fruitState.get();

        if (level.isEmptyBlock(down) && CommonHooks.canCropGrow(level, down, fruit, random.nextInt(growthChance) == 0)) {
            level.setBlock(down, fruit, 2);
            CommonHooks.fireCropGrowPost(level, down, fruit);
        }

        if (super.isRandomlyTicking(state)) {
            super.randomTick(state, level, pos, random);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !state.getValue(PERSISTENT) && level.getBlockState(pos.below()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos.below(), fruitState.get(), 2);
    }
}
