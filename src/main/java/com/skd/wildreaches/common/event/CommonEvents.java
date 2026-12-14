package com.skd.wildreaches.common.event;

/**
 * Fabric has no NeoForge event bus, so every ported handler is registered explicitly from here.
 */
public final class CommonEvents {
    private CommonEvents() {
    }

    public static void register() {
        BasketPickupHandler.init();
        BonemealHandler.init();
        CactusShearingHandler.init();
        EntityBottlingHandler.init();
        FloweringGrassEatHandler.init();
        FruitPlacementHandler.init();
        PlantGrowthHandler.init();
        StickyMouthEventHandler.init();
    }
}
