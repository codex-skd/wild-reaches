// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public class ModTreeGrowers {
    public static final TreeGrower APPLE = create("apple", "apple_grown");
    public static final TreeGrower HAZEL = create("hazel", "hazel_grown");
    public static final TreeGrower LARCH = createLarch();
    public static final TreeGrower GINKGO = create("ginkgo", "ginkgo");

    private static TreeGrower create(String name, String treeId) {
        return new TreeGrower(WildReaches.MOD_ID + ":" + name, Optional.empty(), Optional.of(feature(treeId)), Optional.empty());
    }

    private static TreeGrower createLarch() {
        return new TreeGrower(
                WildReaches.MOD_ID + ":larch",
                0.1F,
                Optional.of(feature("mega_larch")),
                Optional.empty(),
                Optional.of(feature("larch")),
                Optional.of(feature("larch_tall")),
                Optional.empty(),
                Optional.empty()
        );
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> feature(String id) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, id));
    }
}
