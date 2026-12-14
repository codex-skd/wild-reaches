// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity.butterfly.ai;

import com.skd.wildreaches.common.entity.butterfly.AbstractButterfly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ButterflyWanderGoal extends Goal {
    private final AbstractButterfly butterfly;

    public ButterflyWanderGoal(AbstractButterfly butterfly) {
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        this.butterfly = butterfly;
    }

    @Override
    public boolean canUse() {
        return !butterfly.isLanded() && butterfly.getNavigation().isDone() && butterfly.getRandom().nextInt(5) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return butterfly.getNavigation().isInProgress();
    }

    @Override
    public void start() {
        Vec3 randomLocation = getRandomLocation();
        if (randomLocation != null) {
            butterfly.getNavigation().moveTo(butterfly.getNavigation().createPath(BlockPos.containing(randomLocation), 1), 1.0D);
        }
    }

    @Nullable
    private Vec3 getRandomLocation() {
        BlockPos home = butterfly.getRestrictCenter();

        Vec3 direction;
        if (!butterfly.isWithinRestriction(home)) {
            direction = Vec3.atCenterOf(home).subtract(butterfly.position()).normalize();
        } else {
            direction = butterfly.getViewVector(0.0F);
        }

        Vec3 airTarget = HoverRandomPos.getPos(butterfly, 8, 7, direction.x, direction.z, (float) Math.PI / 2F, 2, 1);
        return airTarget != null ? airTarget : AirAndWaterRandomPos.getPos(butterfly, 8, 4, -2, direction.x, direction.z, (float) Math.PI / 2F);
    }
}
