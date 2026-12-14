package com.skd.wildreaches;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.core.registry.ModArmorMaterials;
import com.skd.wildreaches.core.registry.ModBlockEntities;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModCreativeTabs;
import com.skd.wildreaches.core.registry.ModEffects;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.core.registry.ModFeatures;
import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModLootModifiers;
import com.skd.wildreaches.core.registry.ModMenus;
import com.skd.wildreaches.common.item.dispenser.ModDispenserBehaviors;
import com.skd.wildreaches.core.registry.ModParticles;
import com.skd.wildreaches.core.registry.ModPlacementModifierTypes;
import com.skd.wildreaches.core.registry.ModPoiTypes;
import com.skd.wildreaches.core.registry.ModRegions;
import com.skd.wildreaches.core.registry.ModRecipes;
import com.skd.wildreaches.core.registry.ModSounds;
import com.skd.wildreaches.core.registry.ModTreeDecorators;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import com.skd.wildreaches.lib.common.data.FuelHandler;
import com.skd.wildreaches.lib.common.data.conditions.ConfigFlagManager;
import com.skd.wildreaches.lib.util.DataUtil;
import com.skd.wildreaches.lib.registry.RegistryHelper;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(WildReaches.MOD_ID)
public class WildReaches {
    public static final String MOD_ID = "wild_reaches";
    public static final RegistryHelper REGISTRY_HELPER = new RegistryHelper(MOD_ID);
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> LOOT_CONDITION_TYPES = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MOD_ID);

    public WildReaches(IEventBus modBus, ModContainer container) {
        WRConfig.INSTANCE.buildSpec();
        WRConfig.INSTANCE.register(container, modBus);

        WRServerConfig.INSTANCE.buildSpec();
        WRServerConfig.INSTANCE.register(container, modBus);

        REGISTRY_HELPER.registerListeners(modBus);

        ModWoodTypes.init();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModPlacementModifierTypes.PLACEMENT_MODIFIER_TYPES.register(modBus);
        ModTreeDecorators.TREE_DECORATORS.register(modBus);
        ModPoiTypes.POI_TYPES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        CONDITION_SERIALIZERS.register(modBus);
        LOOT_CONDITION_TYPES.register(modBus);

        ConfigFlagManager.registerRecipeCondition(CONDITION_SERIALIZERS);
        ConfigFlagManager.registerLootCondition(LOOT_CONDITION_TYPES);

        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModRegions::register));
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModBlocks::initFlammability));
        modBus.addListener((ModifyDefaultComponentsEvent event) -> {
            ModItems.initFuelValues();
            FuelHandler.applyFuels(event);
            ModItems.initCompostables();
            DataUtil.applyCompostables(event);
        });
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModDispenserBehaviors::register));
        NeoForge.EVENT_BUS.addListener(ModWoodTypes::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(ModRecipes::onServerStarted);

        LOGGER.info("Wild Reaches is loading");
    }
}
