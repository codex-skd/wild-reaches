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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.resources.Identifier;

public class ClientModEvents implements ClientModInitializer {
    public static final ModelLayerLocation BUTTERFLY_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "butterfly"), "main");

    @Override
    public void onInitializeClient() {
        for (WRWoodType type : ModWoodTypes.VALUES) {
            final WRWoodType wood = type;
            EntityRendererRegistry.register(wood.BOAT_TYPE.get(),
                    context -> new WRBoatRenderer(context, WRBoatRenderer.createBoatModelLayer(wood.name)));
        }
        EntityRendererRegistry.register(ModEntities.BUTTERFLY.get(), ButterflyRenderer::new);

        BlockEntityRendererRegistry.register(ModBlockEntities.CHEST.get(), WRChestRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.TRAPPED_CHEST.get(), WRChestRenderer::new);
        @SuppressWarnings({"unchecked", "rawtypes"})
        net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider signRenderer = StandingSignRenderer::new;
        BlockEntityRendererRegistry.register(ModBlockEntities.SIGN.get(), signRenderer);

        ModelLayerRegistry.registerModelLayer(BUTTERFLY_LAYER, ButterflyModel::createBodyLayer);
        for (WRWoodType type : ModWoodTypes.VALUES) {
            ModelLayerRegistry.registerModelLayer(WRBoatRenderer.createBoatModelLayer(type.name), BoatModel::createBoatModel);
        }

        ParticleProviderRegistry.getInstance().register(ModParticles.DANDELION_FLUFF.get(),
                spriteSet -> new DandelionFluffParticle.Factory(spriteSet));

        ClientTooltipComponentCallback.EVENT.register(data ->
                data instanceof BasketTooltipComponent basket ? new ClientBasketTooltipComponent(basket) : null);

        for (WRWoodType type : ModWoodTypes.VALUES) {
            Sheets.SIGN_SPRITES.put(type.getWoodType(), Sheets.SIGN_MAPPER.apply(Identifier.parse(type.getWoodType().name())));
        }

        MenuScreens.register(ModMenus.BASKET.get(), BasketMenuScreen::new);

        ClientColorHandlers.registerBlockColors();
        ClientColorHandlers.registerItemTintSources();
        WildReaches.REGISTRY_HELPER.initRenderTypes();
    }
}
