// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.woodtype;

import com.skd.wildreaches.common.block.fruit.FruitLeavesBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class HazelWoodType extends WRWoodType {
    public HazelWoodType(String name, TreeGrower tree, MapColor woodColor, MapColor barkColor) {
        super(name, tree, woodColor, barkColor);
    }

    @Override
    protected LeavesBlock createLeaves() {
        return new FruitLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(com.skd.wildreaches.lib.registry.BlockEntry.currentId()).mapColor(MapColor.PLANT),
                () -> ModBlocks.HAZELNUT.defaultBlockState(), 20);
    }
}
