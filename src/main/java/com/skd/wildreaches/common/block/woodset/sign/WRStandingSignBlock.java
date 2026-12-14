// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.woodset.sign;

import com.skd.wildreaches.common.blockentity.WRSignBlockEntity;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WRStandingSignBlock extends StandingSignBlock {
    private final WRWoodType woodType;

    public WRStandingSignBlock(WRWoodType woodType, BlockBehaviour.Properties properties) {
        super(woodType.getWoodType(), properties);
        this.woodType = woodType;
    }


    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WRSignBlockEntity(pos, state);
    }
}
