// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.entity;

import com.skd.wildreaches.client.ClientModEvents;
import com.skd.wildreaches.client.model.ButterflyModel;
import com.skd.wildreaches.common.entity.butterfly.Butterfly;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ButterflyRenderer extends MobRenderer<Butterfly, ButterflyModel<Butterfly>> {
    public ButterflyRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterflyModel<>(context.bakeLayer(ClientModEvents.BUTTERFLY_LAYER)), 0.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(Butterfly butterfly) {
        return butterfly.getTexture();
    }

    @Override
    protected void scale(Butterfly butterfly, PoseStack poseStack, float partialTickTime) {
        float scale = butterfly.getSizeModifier();
        poseStack.scale(scale, scale, scale);
    }

    @Override
    protected void setupRotations(Butterfly butterfly, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        if (!butterfly.isLanded()) {
            poseStack.translate(0.0F, 0.1F + Mth.cos(ageInTicks * 0.3F) * 0.1F, 0.0F);
        }
        super.setupRotations(butterfly, poseStack, ageInTicks, rotationYaw, partialTicks, scale);
    }
}
