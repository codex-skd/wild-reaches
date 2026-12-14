// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.lib.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class BlockOffset {
    private BlockOffset() {
    }

    /** Deterministic horizontal plant offset (Minecraft 26.x removed BlockState#getOffset). */
    public static Vec3 get(BlockPos pos) {
        long hash = pos.asLong();
        float x = ((hash & 15L) / 15.0F - 0.5F) * 0.25F;
        float z = (((hash >> 4) & 15L) / 15.0F - 0.5F) * 0.25F;
        return new Vec3(x, 0.0D, z);
    }
}
