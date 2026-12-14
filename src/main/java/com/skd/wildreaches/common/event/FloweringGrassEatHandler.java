// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.common.entity.ai.FloweringGrassEatGoal;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;

public final class FloweringGrassEatHandler {
    private FloweringGrassEatHandler() {
    }

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register(FloweringGrassEatHandler::onEntityJoin);
    }

    private static void onEntityJoin(Entity entity, ServerLevel world) {
        if (entity instanceof Sheep sheep) {
            sheep.goalSelector.addGoal(5, new FloweringGrassEatGoal(sheep));
        }
    }
}
