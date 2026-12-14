// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import java.util.function.Supplier;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.world.tree.decorator.AppleDecorator;
import com.skd.wildreaches.common.world.tree.decorator.HazelnutDecorator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import com.skd.wildreaches.lib.registry.DeferredRegister;


public class ModTreeDecorators {
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(Registries.TREE_DECORATOR_TYPE);

    public static final Supplier<TreeDecoratorType<AppleDecorator>> APPLES =
            TREE_DECORATORS.register("apples", () -> new TreeDecoratorType<>(AppleDecorator.CODEC));
    public static final Supplier<TreeDecoratorType<HazelnutDecorator>> HAZELNUTS =
            TREE_DECORATORS.register("hazelnuts", () -> new TreeDecoratorType<>(HazelnutDecorator.CODEC));
}
