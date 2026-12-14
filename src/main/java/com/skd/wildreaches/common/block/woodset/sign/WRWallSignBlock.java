// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.woodset.sign;

import com.skd.wildreaches.common.blockentity.WRSignBlockEntity;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WRWallSignBlock extends WallSignBlock {
    private final WRWoodType woodType;

    public WRWallSignBlock(WRWoodType woodType, BlockBehaviour.Properties properties) {
        super(woodType.getWoodType(), properties);
        this.woodType = woodType;
    }

    @Override
    public MapCodec<WallSignBlock> codec() {
        return simpleCodec(properties -> new WRWallSignBlock(this.woodType, properties));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WRSignBlockEntity(pos, state);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean isClientSide) {
        return new ItemStack(this.woodType.SIGN.get());
    }

}
