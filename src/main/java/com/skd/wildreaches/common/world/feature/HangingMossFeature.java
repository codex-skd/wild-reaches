// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.world.feature;

import com.skd.wildreaches.common.block.plant.HangingMossBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class HangingMossFeature implements Feature {
    public static final MapCodec<HangingMossFeature> CODEC = MapCodec.unit(HangingMossFeature::new);

    @Override
    public MapCodec<HangingMossFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        var pos = origin;

        BlockState hangingMoss = ModBlocks.HANGING_MOSS.defaultBlockState();

        if (hasEnoughVerticalSpace(level, pos) && hangingMoss.canSurvive(level, pos)) {
            if (random.nextBoolean()) {
                level.setBlock(pos, hangingMoss, 2);
            } else {
                level.setBlock(pos, hangingMoss.setValue(HangingMossBlock.VARIANT, HangingMossBlock.Variant.TOP), 2);
                level.setBlock(pos.below(), hangingMoss.setValue(HangingMossBlock.VARIANT, HangingMossBlock.Variant.BOTTOM), 2);
            }

            return true;
        }

        return false;
    }

    private boolean hasEnoughVerticalSpace(WorldGenLevel reader, BlockPos pos) {
        var cursor = pos.mutable();
        for (int i = 0; i < 3; i++) {
            cursor.move(Direction.DOWN);
            if (!reader.isEmptyBlock(cursor)) {
                return false;
            }
        }

        return true;
    }
}
