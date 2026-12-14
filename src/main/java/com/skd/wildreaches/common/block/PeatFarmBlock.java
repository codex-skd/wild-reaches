// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.CommonHooks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.minecraft.util.TriState;

public class PeatFarmBlock extends FarmlandBlock {
    private static final double GROWTH_RATE_BONUS = 0.1;

    public PeatFarmBlock() {
        super(Blocks.DIRT, Properties.ofFullCopy(Blocks.FARMLAND).setId(BlockEntry.currentId()));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return !defaultBlockState().canSurvive(context.getLevel(), context.getClickedPos())
                ? ModBlocks.PEAT.defaultBlockState() : defaultBlockState();
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, BlockState plant) {
        return plant.getBlock() instanceof CropBlock ? TriState.TRUE : TriState.DEFAULT;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            turnToPeat(state, level, pos);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos up = pos.above();

        int moisture = state.getValue(MOISTURE);
        if (moisture > 0 && hasCrops(level, pos)) {
            BlockState crop = level.getBlockState(up);
            if (crop.isRandomlyTicking() && random.nextDouble() < GROWTH_RATE_BONUS) {
                crop.randomTick(level, up, random);

                if (level.getBlockState(up) != crop) {
                    PeatBlock.makeParticles(level, up, random);
                }
            }
        }

        if (!hasWater(level, pos) && !level.isRainingAt(up)) {
            if (moisture > 0) {
                level.setBlock(pos, state.setValue(MOISTURE, moisture - 1), 2);
            } else if (!hasCrops(level, pos)) {
                turnToPeat(state, level, pos);
            }
        } else if (moisture < MAX_MOISTURE) {
            level.setBlock(pos, state.setValue(MOISTURE, MAX_MOISTURE), 2);
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (!level.isClientSide() && level.getRandom().nextBoolean()
                && CommonHooks.onFarmlandTrample((net.minecraft.server.level.ServerLevel) level, pos, ModBlocks.PEAT.defaultBlockState(), fallDistance, entity)) {
            turnToPeat(level.getBlockState(pos), level, pos);
        }

        entity.causeFallDamage(fallDistance, 1.0F, level.damageSources().fall());
    }

    @Override
    public void turnToBaseBlock(@Nullable Entity sourceEntity, BlockState state, Level level, BlockPos pos) {
        turnToPeat(state, level, pos);
    }

    private boolean hasCrops(BlockGetter level, BlockPos pos) {
        BlockState plant = level.getBlockState(pos.above());
        BlockState state = level.getBlockState(pos);
        return plant.getBlock() instanceof CropBlock && state.canSustainPlant(level, pos, Direction.UP, plant) != TriState.FALSE;
    }

    private boolean hasWater(LevelReader level, BlockPos pos) {
        for (BlockPos blockpos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (level.getFluidState(blockpos).is(FluidTags.WATER)) {
                return true;
            }
        }

        return FarmlandWaterManager.hasBlockWaterTicket(level, pos);
    }

    private void turnToPeat(BlockState state, Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, pushEntitiesUp(state, ModBlocks.PEAT.defaultBlockState(), level, pos));
    }
}
