// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.client.gui.BasketMenuScreen;
import com.skd.wildreaches.client.model.ButterflyModel;
import com.skd.wildreaches.client.particle.DandelionFluffParticle;
import com.skd.wildreaches.client.renderer.blockentity.WRChestItemRenderer;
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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;

public class ClientModEvents implements ClientModInitializer {
    public static final ModelLayerLocation BUTTERFLY_LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "butterfly"), "main");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.BOAT.get(), WRBoatRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTERFLY.get(), ButterflyRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.CHEST.get(), WRChestRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.TRAPPED_CHEST.get(), WRChestRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SIGN.get(), SignRenderer::new);

        EntityModelLayerRegistry.registerModelLayer(BUTTERFLY_LAYER, ButterflyModel::createBodyLayer);
        for (WRWoodType type : ModWoodTypes.VALUES) {
            EntityModelLayerRegistry.registerModelLayer(WRBoatRenderer.createBoatModelLayer(type.name), BoatModel::createBodyModel);
        }

        ParticleFactoryRegistry.getInstance().register(ModParticles.DANDELION_FLUFF.get(), DandelionFluffParticle.Factory::new);

        TooltipComponentCallback.EVENT.register(data ->
                data instanceof BasketTooltipComponent basket ? new ClientBasketTooltipComponent(basket) : null);

        for (WRWoodType type : ModWoodTypes.VALUES) {
            Sheets.SIGN_MATERIALS.put(type.getWoodType(), new net.minecraft.client.resources.model.Material(
                    Sheets.SIGN_SHEET, ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "entity/signs/" + type.name)));
            BuiltinItemRendererRegistry.INSTANCE.register(type.CHEST.get(), WRChestItemRenderer.INSTANCE::renderByItem);
            BuiltinItemRendererRegistry.INSTANCE.register(type.TRAPPED_CHEST.get(), WRChestItemRenderer.INSTANCE::renderByItem);
        }
        MenuScreens.register(ModMenus.BASKET.get(), BasketMenuScreen::new);

        ClientColorHandlers.registerBlockColors();
        ClientColorHandlers.registerItemColors();
        WildReaches.REGISTRY_HELPER.initRenderTypes();
    }
}
