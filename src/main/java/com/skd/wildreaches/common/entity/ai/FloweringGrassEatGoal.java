// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity.ai;

import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;

public class FloweringGrassEatGoal extends Goal {
    private final Mob mob;
    private final Level level;
    private int eatAnimationTick;

    public FloweringGrassEatGoal(Mob mob) {
        this.mob = mob;
        this.level = mob.level();
    }

    @Override
    public boolean canUse() {
        if (this.mob.getRandom().nextInt(this.mob.isBaby() ? 50 : 1000) != 0) {
            return false;
        }

        return this.level.getBlockState(this.mob.blockPosition().below()).getBlock() == ModBlocks.FLOWERING_GRASS.get();
    }

    @Override
    public void start() {
        this.eatAnimationTick = adjustedTickDelay(40);
        this.level.broadcastEntityEvent(this.mob, (byte) 10);
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.eatAnimationTick = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.eatAnimationTick > 0;
    }

    public int getEatAnimationTick() {
        return this.eatAnimationTick;
    }

    @Override
    public void tick() {
        this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);

        if (this.eatAnimationTick == adjustedTickDelay(4)) {
            BlockPos down = this.mob.blockPosition().below();
            BlockState state = this.level.getBlockState(down);

            if (state.getBlock() == ModBlocks.FLOWERING_GRASS.get()) {
                if (this.level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    this.level.levelEvent(2001, down, Block.getId(state));
                    this.level.setBlock(down, Blocks.DIRT.defaultBlockState(), 2);
                }

                this.mob.ate();
            }
        }
    }
}
