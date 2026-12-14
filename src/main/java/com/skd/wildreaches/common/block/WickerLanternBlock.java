// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WickerLanternBlock extends LanternBlock {
    private static final VoxelShape GROUNDED_SHAPE = box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D);
    private static final VoxelShape HANGING_SHAPE = box(4.0D, 2.0D, 4.0D, 12.0D, 10.0D, 12.0D);

    public WickerLanternBlock() {
        super(BlockBehaviour.Properties.of().setId(BlockEntry.currentId())
                .mapColor(MapColor.WOOD)
                .strength(3.5F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> 15)
                .noOcclusion());
    }

    @Override
    public MapCodec<LanternBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : GROUNDED_SHAPE;
    }
}
