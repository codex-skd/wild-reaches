// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.mixin;

import com.skd.wildreaches.common.event.PlantGrowthHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the NeoForge ForgeHooks.onCropsGrowPre/Post patch inside CactusBlock: cactus growth
 * with height variation and cactus flowers.
 */
@Mixin(CactusBlock.class)
public abstract class CactusBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void wildreaches$cropGrowHook(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        PlantGrowthHandler.tickCactus(level, pos, state);
        ci.cancel();
    }
}
