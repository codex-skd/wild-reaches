// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public class ModTreeGrowers {
    public static final TreeGrower APPLE = create("apple", "apple_grown");
    public static final TreeGrower HAZEL = create("hazel", "hazel_grown");
    public static final TreeGrower LARCH = createLarch();
    public static final TreeGrower GINKGO = create("ginkgo", "ginkgo");

    private static TreeGrower create(String name, String treeId) {
        ResourceKey<Feature> tree = feature(treeId);
        return new TreeGrower(WildReaches.MOD_ID + ":" + name, WeightedList.of(tree), WeightedList.of(), WeightedList.of(), tree);
    }

    private static TreeGrower createLarch() {
        ResourceKey<Feature> megaLarch = feature("mega_larch");
        ResourceKey<Feature> larch = feature("larch");
        ResourceKey<Feature> larchTall = feature("larch_tall");
        return new TreeGrower(
                WildReaches.MOD_ID + ":larch",
                WeightedList.of(new Weighted<>(larch, 9), new Weighted<>(larchTall, 1)),
                WeightedList.of(megaLarch),
                WeightedList.of(),
                larch
        );
    }

    private static ResourceKey<Feature> feature(String id) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, id));
    }
}
