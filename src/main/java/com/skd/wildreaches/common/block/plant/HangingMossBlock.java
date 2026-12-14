// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

public class HangingMossBlock extends HangingPlantBlock implements BonemealableBlock {
    public enum Variant implements StringRepresentable {
        SINGLE("single"), TOP("top"), BOTTOM("bottom");

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static final VoxelShape TOP_SHAPE = box(3, 0, 3, 13, 16, 13);
    public static final VoxelShape BOTTOM_SHAPE = box(3, 6, 3, 13, 16, 13);

    public static final EnumProperty<Variant> VARIANT = EnumProperty.create("variant", Variant.class);

    public HangingMossBlock() {
        super();
        registerDefaultState(getStateDefinition().any().setValue(VARIANT, Variant.SINGLE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return state.getValue(VARIANT) == Variant.TOP ? TOP_SHAPE : BOTTOM_SHAPE;
    }

    @Override
    protected boolean isValidGround(BlockState state, BlockState ground, BlockGetter level, BlockPos groundPos) {
        if (ground.getBlock() == this) {
            return ground.getValue(VARIANT) != Variant.BOTTOM;
        }

        return ground.isFaceSturdy(level, groundPos, Direction.DOWN);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState ground = context.getLevel().getBlockState(context.getClickedPos().above());
        if (ground.getBlock() == this && ground.getValue(VARIANT) != Variant.BOTTOM) {
            return defaultBlockState().setValue(VARIANT, Variant.BOTTOM);
        }

        return super.getStateForPlacement(context);
    }

    @Override
    protected BlockState updateShape(BlockState stateIn, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {
        if (facing == Direction.DOWN) {
            if (stateIn.getValue(VARIANT) == Variant.SINGLE && facingState.getBlock() == this) {
                return super.updateShape(stateIn.setValue(VARIANT, Variant.TOP), level, ticks, currentPos, facing, facingPos, facingState, random);
            } else if (stateIn.getValue(VARIANT) == Variant.TOP && facingState.getBlock() != this) {
                return super.updateShape(defaultBlockState(), level, ticks, currentPos, facing, facingPos, facingState, random);
            }
        } else if (facing == Direction.UP) {
            if (facingState.getBlock() == this && facingState.getValue(VARIANT) != Variant.BOTTOM) {
                return stateIn.setValue(VARIANT, Variant.BOTTOM);
            }

            if (isValidGround(stateIn, facingState, level, facingPos)) {
                return stateIn.setValue(VARIANT, Variant.SINGLE);
            }
        }

        return super.updateShape(stateIn, level, ticks, currentPos, facing, facingPos, facingState, random);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState blockState) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state) {
        int numAttempts = 4;

        if (state.getValue(VARIANT) == Variant.SINGLE && world.isEmptyBlock(pos.below()) && random.nextBoolean()) {
            world.setBlockAndUpdate(pos, state.setValue(VARIANT, Variant.TOP));
            world.setBlockAndUpdate(pos.below(), state.setValue(VARIANT, Variant.BOTTOM));
            numAttempts = 2;
        }

        for (int i = 0; i < numAttempts; i++) {
            BlockState moss = this.defaultBlockState();

            int x = random.nextInt(4) - random.nextInt(4);
            int y = random.nextInt(2) - random.nextInt(2);
            int z = random.nextInt(4) - random.nextInt(4);
            if (x == 0 && z == 0) {
                continue;
            }

            BlockPos nextPos = pos.offset(x, y, z);
            if (world.isEmptyBlock(nextPos) && moss.canSurvive(world, nextPos)) {
                world.setBlockAndUpdate(nextPos, moss);
            }
        }
    }
}
