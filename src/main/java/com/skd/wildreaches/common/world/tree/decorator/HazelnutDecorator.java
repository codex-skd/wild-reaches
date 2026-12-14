// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.tree.decorator;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.common.block.fruit.AbstractFruitBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModTreeDecorators;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class HazelnutDecorator extends TreeDecorator {
    public static final HazelnutDecorator INSTANCE = new HazelnutDecorator();
    public static final MapCodec<HazelnutDecorator> CODEC = MapCodec.unit(INSTANCE);

    @Override
    protected TreeDecoratorType<?> type() {
        return ModTreeDecorators.HAZELNUTS.get();
    }

    @Override
    public void place(Context context) {
        BlockState hazelnut = ModBlocks.HAZELNUT.defaultBlockState();

        for (BlockPos pos : context.leaves()) {
            BlockPos down = pos.below();
            if (context.isAir(down) && context.random().nextFloat() < 0.33f) {
                context.setBlock(down, hazelnut.setValue(AbstractFruitBlock.AGE, context.random().nextInt(8)));
            }
        }
    }
}
