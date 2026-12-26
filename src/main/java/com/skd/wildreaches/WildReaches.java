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
import com.skd.wildreaches.lib.registry.RegistryHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod(WildReaches.MOD_ID)
public class WildReaches {
    public static final String MOD_ID = "wild_reaches";
    public static final RegistryHelper REGISTRY_HELPER = new RegistryHelper(MOD_ID);
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS = DeferredRegister.create(ForgeRegistries.Keys.CONDITION_SERIALIZERS, MOD_ID);
    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITION_TYPES = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MOD_ID);

    public WildReaches() {
        WRConfig.INSTANCE.buildSpec();
        WRConfig.INSTANCE.register();
        WRConfig.INSTANCE.sync();

        WRServerConfig.INSTANCE.buildSpec();
        WRServerConfig.INSTANCE.register();

        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModWoodTypes.init();

        ModBlocks.BLOCKS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModItems.ITEMS.register(bus);
        ModMenus.MENUS.register(bus);
        ModParticles.PARTICLES.register(bus);
        ModArmorMaterials.ARMOR_MATERIALS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModRecipes.RECIPE_SERIALIZERS.register(bus);
        ModLootModifiers.LOOT_MODIFIERS.register(bus);
        ModFeatures.FEATURES.register(bus);
        ModPlacementModifierTypes.PLACEMENT_MODIFIER_TYPES.register(bus);
        ModTreeDecorators.TREE_DECORATORS.register(bus);
        ModPoiTypes.POI_TYPES.register(bus);
        ModCreativeTabs.TABS.register(bus);
        CONDITION_SERIALIZERS.register(bus);
        LOOT_CONDITION_TYPES.register(bus);

        ConfigFlagManager.registerRecipeCondition(CONDITION_SERIALIZERS);
        ConfigFlagManager.registerLootCondition(LOOT_CONDITION_TYPES);

        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModRegions::register));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModBlocks::initFlammability));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModItems::initFuelValues));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModItems::initCompostables));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModDispenserBehaviors::register));
        FuelHandler.registerListener();
        MinecraftForge.EVENT_BUS.addListener(ModWoodTypes::onBlockToolModification);
        MinecraftForge.EVENT_BUS.addListener(ModRecipes::onServerStarted);

        LOGGER.info("Wild Reaches is loading");
    }
}
