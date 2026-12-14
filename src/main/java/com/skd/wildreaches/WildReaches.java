package com.skd.wildreaches;

import com.mojang.logging.LogUtils;
import com.skd.wildreaches.common.item.dispenser.ModDispenserBehaviors;
import com.skd.wildreaches.core.registry.ModArmorMaterials;
import com.skd.wildreaches.core.registry.ModBlockEntities;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModCreativeTabs;
import com.skd.wildreaches.core.registry.ModEffects;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.core.registry.ModFeatures;
import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModMenus;
import com.skd.wildreaches.core.registry.ModParticles;
import com.skd.wildreaches.core.registry.ModPlacementModifierTypes;
import com.skd.wildreaches.core.registry.ModPoiTypes;
import com.skd.wildreaches.core.registry.ModRecipes;
import com.skd.wildreaches.core.registry.ModSounds;
import com.skd.wildreaches.core.registry.ModTreeDecorators;
import com.skd.wildreaches.core.registry.ModTreeGrowers;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import com.skd.wildreaches.lib.common.data.FuelHandler;
import com.skd.wildreaches.lib.common.data.conditions.ConfigFlagManager;
import com.skd.wildreaches.lib.registry.RegistryHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;

public class WildReaches implements ModInitializer {
    public static final String MOD_ID = "wild_reaches";
    public static final RegistryHelper REGISTRY_HELPER = new RegistryHelper(MOD_ID);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean configInitialized;
    private static boolean registriesInitialized;

    /**
     * TerraBlender's entrypoint can run before the mod's own main entrypoint on Fabric, so the
     * config has to be buildable from there as well. Safe to call more than once.
     */
    public static synchronized void ensureConfig() {
        if (configInitialized) {
            return;
        }
        configInitialized = true;

        WRConfig.INSTANCE.buildSpec();
        WRConfig.INSTANCE.register();
        WRConfig.INSTANCE.sync();
    }

    /**
     * TerraBlender builds the surface rules (which reference mod blocks) from its own entrypoint,
     * possibly before the main one, so registration must be triggerable from there. Idempotent.
     */
    public static synchronized void ensureRegistered() {
        if (registriesInitialized) {
            return;
        }
        registriesInitialized = true;

        ensureConfig();
        ModWoodTypes.init();

        // Touch every registry holder so their static fields are created before registering.
        ModBlocks.BLOCKS.getClass();
        ModBlockEntities.BLOCK_ENTITIES.getClass();
        ModEntities.ENTITIES.getClass();
        ModEffects.EFFECTS.getClass();
        ModItems.ITEMS.getClass();
        ModMenus.MENUS.getClass();
        ModParticles.PARTICLES.getClass();
        ModArmorMaterials.ARMOR_MATERIALS.getClass();
        ModSounds.SOUNDS.getClass();
        ModRecipes.RECIPE_SERIALIZERS.getClass();
        ModFeatures.FEATURES.getClass();
        ModPlacementModifierTypes.PLACEMENT_MODIFIER_TYPES.getClass();
        ModTreeDecorators.TREE_DECORATORS.getClass();
        ModPoiTypes.POI_TYPES.getClass();
        ModCreativeTabs.TABS.getClass();
        ModTreeGrowers.APPLE.getClass();

        REGISTRY_HELPER.registerAll();
    }

    @Override
    public void onInitialize() {
        ensureConfig();

        WRServerConfig.INSTANCE.buildSpec();
        WRServerConfig.INSTANCE.register();

        ensureRegistered();

        REGISTRY_HELPER.registerAttributes();
        ModEntities.registerSpawnPlacements();

        com.skd.wildreaches.common.world.WRBiomeModifiers.register();

        ConfigFlagManager.registerRecipeCondition();
        ConfigFlagManager.registerLootCondition();

        ModBlocks.initFlammability();
        ModItems.initFuelValues();
        ModItems.initCompostables();
        ModDispenserBehaviors.register();
        com.skd.wildreaches.common.item.block.CaltropsItem.registerItemTicking();
        FuelHandler.init();

        com.skd.wildreaches.common.event.CommonEvents.register();
        com.skd.wildreaches.core.registry.ModLootModifiers.init();
        com.skd.wildreaches.core.ModTradesHandler.init();

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
                ModRecipes.onServerStarted(server.getRecipeManager(), server.registryAccess()));

        LOGGER.info("Wild Reaches is loading");
    }
}
