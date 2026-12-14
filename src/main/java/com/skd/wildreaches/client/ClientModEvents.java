// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.client.gui.BasketMenuScreen;
import com.skd.wildreaches.client.model.ButterflyModel;
import com.skd.wildreaches.client.particle.DandelionFluffParticle;
import com.skd.wildreaches.client.renderer.blockentity.WRChestRenderer;
import com.skd.wildreaches.client.renderer.entity.ButterflyRenderer;
import com.skd.wildreaches.client.renderer.entity.WRBoatRenderer;
import com.skd.wildreaches.client.tooltip.ClientBasketTooltipComponent;
import com.skd.wildreaches.common.item.block.BasketTooltipComponent;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModBlockEntities;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.core.registry.ModMenus;
import com.skd.wildreaches.core.registry.ModParticles;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = WildReaches.MOD_ID, value = Dist.CLIENT)
public class ClientModEvents {
    public static final ModelLayerLocation BUTTERFLY_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "butterfly"), "main");

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BOAT.get(), WRBoatRenderer::new);
        event.registerEntityRenderer(ModEntities.BUTTERFLY.get(), ButterflyRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.CHEST.get(), WRChestRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TRAPPED_CHEST.get(), WRChestRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SIGN.get(), SignRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BUTTERFLY_LAYER, ButterflyModel::createBodyLayer);
        for (WRWoodType type : ModWoodTypes.VALUES) {
            event.registerLayerDefinition(WRBoatRenderer.createBoatModelLayer(type.name), BoatModel::createBodyModel);
        }
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.DANDELION_FLUFF.get(), DandelionFluffParticle.Factory::new);
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(BasketTooltipComponent.class, ClientBasketTooltipComponent::new);
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BASKET.get(), BasketMenuScreen::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (WRWoodType type : ModWoodTypes.VALUES) {
                Sheets.addWoodType(type.getWoodType());
            }
        });
    }
}
