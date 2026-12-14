// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.entity;

import com.skd.wildreaches.client.ClientModEvents;
import com.skd.wildreaches.client.model.ButterflyModel;
import com.skd.wildreaches.common.entity.butterfly.Butterfly;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ButterflyRenderer extends MobRenderer<Butterfly, ButterflyModel.RenderState, ButterflyModel> {
    public ButterflyRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterflyModel(context.bakeLayer(ClientModEvents.BUTTERFLY_LAYER)), 0.2F);
    }

    @Override
    public ButterflyModel.RenderState createRenderState() {
        return new ButterflyModel.RenderState();
    }

    @Override
    public void extractRenderState(Butterfly butterfly, ButterflyModel.RenderState state, float partialTicks) {
        super.extractRenderState(butterfly, state, partialTicks);
        state.landed = butterfly.isLanded();
        state.wingRotation = butterfly.getWingRotation(state.ageInTicks);
        state.texture = butterfly.getTexture();
        state.sizeModifier = butterfly.getSizeModifier();
    }

    @Override
    public Identifier getTextureLocation(ButterflyModel.RenderState state) {
        return state.texture;
    }

    @Override
    protected void scale(ButterflyModel.RenderState state, PoseStack poseStack) {
        float scale = state.sizeModifier;
        poseStack.scale(scale, scale, scale);
    }

    @Override
    protected void setupRotations(ButterflyModel.RenderState state, PoseStack poseStack, float ageInTicks, float rotationYaw) {
        if (!state.landed) {
            poseStack.translate(0.0F, 0.1F + Mth.cos(ageInTicks * 0.3F) * 0.1F, 0.0F);
        }
        super.setupRotations(state, poseStack, ageInTicks, rotationYaw);
    }
}
