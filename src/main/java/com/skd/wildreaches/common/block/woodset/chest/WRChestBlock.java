// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.woodset.chest;

import com.skd.wildreaches.common.blockentity.WRChestBlockEntity;
import com.skd.wildreaches.core.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WRChestBlock extends ChestBlock {
    public WRChestBlock(BlockBehaviour.Properties properties) {
        super(ModBlockEntities.CHEST::get, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
    }

    @Override
    public MapCodec<WRChestBlock> codec() {
        return simpleCodec(WRChestBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WRChestBlockEntity(pos, state);
    }
}
