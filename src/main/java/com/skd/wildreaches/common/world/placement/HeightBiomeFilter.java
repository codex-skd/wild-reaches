// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

public class HeightBiomeFilter implements PlacementFilter {
    public static final MapCodec<HeightBiomeFilter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("min_height").orElse(0).forGetter(filter -> filter.minHeight),
            Codec.INT.fieldOf("max_height").orElse(256).forGetter(filter -> filter.maxHeight)
    ).apply(instance, HeightBiomeFilter::new));

    private final int minHeight;
    private final int maxHeight;

    private HeightBiomeFilter(int minHeight, int maxHeight) {
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
    }

    public static HeightBiomeFilter above(int minHeight) {
        return new HeightBiomeFilter(minHeight, 256);
    }

    public static HeightBiomeFilter below(int maxHeight) {
        return new HeightBiomeFilter(0, maxHeight);
    }

    public static HeightBiomeFilter between(int minHeight, int maxHeight) {
        return new HeightBiomeFilter(minHeight, maxHeight);
    }

    @Override
    public boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return minHeight <= pos.getY() && pos.getY() <= maxHeight;
    }

    @Override
    public MapCodec<? extends HeightBiomeFilter> codec() {
        return CODEC;
    }
}
