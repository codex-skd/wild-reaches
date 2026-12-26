// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class DataUtil {
    public static void registerFlammable(Supplier<? extends Block> block, int flameOdds, int burnOdds) {
        ((FireBlock) Blocks.FIRE).setFlammable(block.get(), flameOdds, burnOdds);
    }

    public static void registerCompostable(ItemLike itemProvider, float value) {
        ComposterBlock.COMPOSTABLES.put(itemProvider.asItem(), value);
    }
}
