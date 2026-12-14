// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.fruit;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AppleBlock extends AbstractFruitBlock {
    private static final VoxelShape SMALL_SHAPE = box(6, 9, 6, 10, 13, 10);
    private static final VoxelShape BIG_SHAPE = box(5, 7, 5, 11, 13, 11);

    public AppleBlock() {
        super(BlockBehaviour.Properties.of().setId(BlockEntry.currentId()).mapColor(MapColor.COLOR_RED).strength(0.2F).sound(SoundType.WOOD).dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ), () -> Items.APPLE, 15);
    }

    @Override
    protected MapCodec<? extends AbstractFruitBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(pos);
        return (state.getValue(AGE) < 2 ? SMALL_SHAPE : BIG_SHAPE).move(offset.x, offset.y, offset.z);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState up = level.getBlockState(pos.above());
        return up.is(ModWoodTypes.APPLE.LEAVES.get());
    }
}
