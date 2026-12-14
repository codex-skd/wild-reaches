// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CaribouMossBlock extends BushBlock implements BonemealableBlock {
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 4.0D, 14.0D);

    public CaribouMossBlock() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).setId(BlockEntry.currentId()).offsetType(BlockBehaviour.OffsetType.XZ).dynamicShape());
    }

    @Override
    public MapCodec<BushBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(pos);
        return SHAPE.move(offset.x, offset.y, offset.z);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        for (int i = 0; i < 3; i++) {
            int x = random.nextInt(3) - random.nextInt(3);
            int y = random.nextInt(2) - random.nextInt(2);
            int z = random.nextInt(3) - random.nextInt(3);
            if (x == 0 && z == 0) {
                continue;
            }

            BlockPos nextPos = pos.offset(x, y, z);
            if (level.isEmptyBlock(nextPos) || level.getBlockState(nextPos).is(Blocks.SNOW)) {
                tryPlaceMoss(level, nextPos);
            }
        }
    }

    public static boolean tryPlaceMoss(ServerLevel level, BlockPos pos) {
        BlockState floor = ModBlocks.CARIBOU_MOSS.defaultBlockState();
        if (floor.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, floor);
            return true;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState wall = ModBlocks.CARIBOU_MOSS_WALL.defaultBlockState().setValue(CaribouMossWallBlock.FACING, direction.getOpposite());
            if (wall.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, wall);
                return true;
            }
        }

        return false;
    }
}
