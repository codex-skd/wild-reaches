// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.entity.WRBoat;
import com.skd.wildreaches.common.entity.butterfly.AbstractButterfly;
import com.skd.wildreaches.common.entity.butterfly.Butterfly;
import com.skd.wildreaches.lib.registry.EntityEntry;
import com.skd.wildreaches.lib.registry.MobEntry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.skd.wildreaches.WildReaches.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            WildReaches.REGISTRY_HELPER.getOrCreateRegistry(ForgeRegistries.ENTITY_TYPES);

    public static final EntityEntry<WRBoat> BOAT = WildReaches.REGISTRY_HELPER.createEntity("boat",
            EntityType.Builder.<WRBoat>of(WRBoat::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F)
                    .eyeHeight(0.5625F)
                    .clientTrackingRange(10));

    public static final MobEntry<Butterfly> BUTTERFLY = WildReaches.REGISTRY_HELPER.createMob("butterfly",
            EntityType.Builder.<Butterfly>of(Butterfly::new, MobCategory.AMBIENT)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(5))
            .withSpawnEgg(0xc02f03, 0x0f1016)
            .withAttributes(() -> AbstractButterfly.createAttributes().build())
            .build();

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(BUTTERFLY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Butterfly::canSpawn, net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
