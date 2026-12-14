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

public class AppleDecorator extends TreeDecorator {
    public static final AppleDecorator INSTANCE = new AppleDecorator();
    public static final MapCodec<AppleDecorator> CODEC = MapCodec.unit(INSTANCE);

    @Override
    protected TreeDecoratorType<?> type() {
        return ModTreeDecorators.APPLES.get();
    }

    @Override
    public void place(Context context) {
        BlockState apple = ModBlocks.APPLE.defaultBlockState();

        for (BlockPos pos : context.leaves()) {
            BlockPos down = pos.below();
            if (context.isAir(down) && context.random().nextFloat() < 0.25f) {
                context.setBlock(down, apple.setValue(AbstractFruitBlock.AGE, context.random().nextInt(8)));
            }
        }
    }
}
