// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterflyModel extends EntityModel<ButterflyModel.RenderState> {
    private final ModelPart group;
    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    private static final float MIN_WING_ANGLE = (float) Math.PI * 0.2f;
    private static final float MAX_WING_ANGLE = (float) Math.PI * 0.8f;

    public ButterflyModel(ModelPart root) {
        super(root);
        this.group = root.getChild("group");
        this.body = this.group.getChild("body");
        this.leftWing = this.body.getChild("leftWing");
        this.rightWing = this.body.getChild("rightWing");
    }

    @Override
    public void setupAnim(RenderState butterfly) {
        group.xRot = butterfly.landed ? 0.0F : -0.2618F;

        float wingAngle = Mth.lerp(butterfly.wingRotation, MIN_WING_ANGLE, MAX_WING_ANGLE);
        leftWing.zRot = wingAngle;
        rightWing.zRot = -wingAngle;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition group = root.addOrReplaceChild("group", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = group.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -1.0F, -2.0F, 1.0F, 1.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("antennae",
                CubeListBuilder.create()
                        .texOffs(29, 12)
                        .addBox(-7.0F, -4.0F, 0.0F, 7.0F, 4.0F, 0.0F),
                PartPose.offsetAndRotation(3.0F, -1.0F, -2.0F, 1.0472F, 0.0F, 0.0F));

        body.addOrReplaceChild("leftWing",
                CubeListBuilder.create()
                        .texOffs(8, 11)
                        .addBox(0.0F, -7.0F, 0.0F, 0.0F, 13.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 2.0F, 1.5708F, 0.0F, 0.7854F));

        body.addOrReplaceChild("rightWing",
                CubeListBuilder.create()
                        .texOffs(8, 11).mirror()
                        .addBox(0.0F, -7.0F, 0.0F, 0.0F, 13.0F, 8.0F),
                PartPose.offsetAndRotation(-1.0F, -0.5F, 2.0F, 1.5708F, 0.0F, -0.7854F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static class RenderState extends LivingEntityRenderState {
        public boolean landed;
        public float wingRotation;
        public float sizeModifier = 1.0F;
        public net.minecraft.resources.Identifier texture;
    }
}
