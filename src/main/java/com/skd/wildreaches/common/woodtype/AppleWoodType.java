// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.woodtype;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.fruit.FruitLeavesBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.lib.registry.BlockEntry;
import com.skd.wildreaches.lib.util.DataUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class AppleWoodType extends WRWoodType {
    public final BlockEntry<LeavesBlock> BLOSSOMING_LEAVES;

    public AppleWoodType(String name, TreeGrower tree, MapColor woodColor, MapColor barkColor) {
        super(name, tree, woodColor, barkColor);
        BLOSSOMING_LEAVES = WildReaches.REGISTRY_HELPER.<LeavesBlock>createBlock("blossoming_" + name + "_leaves",
                () -> new FruitLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(BlockEntry.currentId()).mapColor(MapColor.PLANT),
                        () -> ModBlocks.APPLE.defaultBlockState(), 50))
                .cutoutMippedRender().build();
    }

    @Override
    protected LeavesBlock createLeaves() {
        return new FruitLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(BlockEntry.currentId()).mapColor(MapColor.PLANT),
                () -> ModBlocks.APPLE.defaultBlockState(), 50);
    }

    @Override
    public void initFlammability() {
        super.initFlammability();
        DataUtil.registerFlammable(BLOSSOMING_LEAVES, 30, 60);
    }
}
