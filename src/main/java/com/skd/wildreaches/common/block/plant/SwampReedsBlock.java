// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;

import javax.annotation.Nullable;

public class SwampReedsBlock extends SugarCaneBlock implements SimpleWaterloggedBlock {
    public enum Variant implements StringRepresentable {
        SINGLE("single"), TOP("top"), MIDDLE("middle"), BOTTOM("bottom");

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

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Variant> VARIANT = EnumProperty.create("variant", Variant.class);

    public SwampReedsBlock() {
        super(BlockBehaviour.Properties.of().setId(BlockEntry.currentId()).mapColor(MapColor.WOOD)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS));

        registerDefaultState(stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(WATERLOGGED, false)
                .setValue(VARIANT, Variant.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
        builder.add(VARIANT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();

        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }

        boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
        Variant variant = level.getBlockState(pos.below()).getBlock() == this ? Variant.TOP : Variant.SINGLE;

        return state.setValue(WATERLOGGED, waterlogged).setValue(VARIANT, variant);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState stateIn, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {
        if (stateIn.getValue(WATERLOGGED)) {
            ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (facing == Direction.UP) {
            var variant = stateIn.getValue(VARIANT);

            if (facingState.getBlock() == this) {
                if (variant == Variant.SINGLE) {
                    variant = Variant.BOTTOM;
                } else if (variant == Variant.TOP) {
                    variant = Variant.MIDDLE;
                }
            } else {
                if (variant == Variant.BOTTOM) {
                    variant = Variant.SINGLE;
                } else if (variant == Variant.MIDDLE) {
                    variant = Variant.TOP;
                }
            }

            return super.updateShape(stateIn.setValue(VARIANT, variant), level, ticks, currentPos, facing, facingPos, facingState, random);
        }

        return super.updateShape(stateIn, level, ticks, currentPos, facing, facingPos, facingState, random);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos up = pos.above();
        if (world.getFluidState(up).is(FluidTags.WATER) || world.getBlockState(up).is(Blocks.FROSTED_ICE)) {
            return false;
        }

        BlockPos down = pos.below();
        BlockState soil = world.getBlockState(down);
        if (soil.getBlock() == this || soil.canSustainPlant(world, down, Direction.UP, this.defaultBlockState()) != net.minecraft.util.TriState.FALSE) {
            return true;
        }

        if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.DIRT) || soil.is(Blocks.COARSE_DIRT) || soil.is(Blocks.PODZOL) || soil.is(Blocks.SAND) || soil.is(Blocks.RED_SAND) || soil.is(ModBlocks.PEAT.get())) {
            if (state.getValue(WATERLOGGED)) {
                return true;
            }

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState neighbor = world.getBlockState(down.relative(direction));
                FluidState fluidState = world.getFluidState(down.relative(direction));
                if (fluidState.is(FluidTags.WATER) || neighbor.is(Blocks.FROSTED_ICE)) {
                    return true;
                }
            }
        }

        return false;
    }
}
