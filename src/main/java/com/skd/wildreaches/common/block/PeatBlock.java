// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WRServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.minecraft.util.TriState;

public class PeatBlock extends Block {
    public PeatBlock() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).setId(BlockEntry.currentId()).randomTicks());
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);

        BlockPos plantPos = pos.above();
        BlockState plant = level.getBlockState(plantPos);

        while (!plant.isAir() && level.getBlockState(plantPos.above()).getBlock() == plant.getBlock()) {
            plantPos = plantPos.above();
            plant = level.getBlockState(plantPos);
        }

        if ((plant.getBlock() instanceof BonemealableBlock || plant.getBlock() instanceof SugarCaneBlock) && plant.isRandomlyTicking()) {
            if (random.nextDouble() < WRServerConfig.Peat.growthRateBonus.get()) {
                BlockPos up = plantPos.above();
                BlockState above = level.getBlockState(up);

                plant.randomTick(level, plantPos, random);

                if (WRServerConfig.Peat.particlesEnabled.get() && (level.getBlockState(plantPos) != plant || level.getBlockState(up) != above)) {
                    makeParticles(level, up, random);
                }
            }
        }
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, BlockState plant) {
        return Blocks.DIRT.canSustainPlant(Blocks.DIRT.defaultBlockState(), level, pos, facing, plant);
    }

    public static void makeParticles(ServerLevel level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 8; i++) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double xSpeed = random.nextGaussian() * 0.02D;
            double ySpeed = random.nextGaussian() * 0.02D;
            double zSpeed = random.nextGaussian() * 0.02D;

            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 1, xSpeed, ySpeed, zSpeed, 0.0D);
        }
    }
}
