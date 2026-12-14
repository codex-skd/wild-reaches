// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.util;

import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class DataUtil {
    public static void registerFlammable(Supplier<? extends Block> block, int flameOdds, int burnOdds) {
        FlammableBlockRegistry.getDefaultInstance().add(block.get(), flameOdds, burnOdds);
    }

    public static void registerCompostable(ItemLike itemProvider, float value) {
        CompostingChanceRegistry.INSTANCE.add(itemProvider, value);
    }
}
