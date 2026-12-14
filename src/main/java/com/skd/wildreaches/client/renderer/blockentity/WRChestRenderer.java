// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.woodset.chest.WRTrappedChestBlock;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * Chest renderer that selects the mod's own per-wood chest sprites instead of the
 * vanilla sprite sheet material. Item rendering is data driven in 26.x.
 */
public class WRChestRenderer<T extends BlockEntity & LidBlockEntity> extends ChestRenderer<T> {
    public static Block inventoryBlock;

    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public WRChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
    }

    @Override
    public ChestRenderState createRenderState() {
        return new WRChestRenderState();
    }

    @Override
    public void extractRenderState(T blockEntity, ChestRenderState state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);

        if (state instanceof WRChestRenderState wrState) {
            Block block = inventoryBlock != null ? inventoryBlock : blockEntity.getBlockState().getBlock();
            boolean trapped = block instanceof WRTrappedChestBlock || inventoryBlock instanceof WRTrappedChestBlock;
            WRWoodType woodType = getWoodType(block);

            String suffix = switch (state.type) {
                case LEFT -> "left";
                case RIGHT -> "right";
                default -> "single";
            };
            String path = woodType.name + "/" + (trapped ? "trapped_" : "") + suffix;
            wrState.sprite = Sheets.CHEST_MAPPER.apply(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, path));
        }
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState cameraState) {
        if (!(state instanceof WRChestRenderState wrState) || wrState.sprite == null) {
            super.submit(state, poseStack, collector, cameraState);
            return;
        }

        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));

        float openness = 1.0F - state.open;
        openness = 1.0F - openness * openness * openness;

        ChestModel model = this.models.select(state.type);
        collector.submitModel(model, openness, poseStack, state.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, wrState.sprite, this.sprites, 0);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(model, openness, poseStack,
                    wrState.sprite.renderType(model.renderType()), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poseStack.popPose();
    }

    public static class WRChestRenderState extends ChestRenderState {
        public SpriteId sprite;
    }

    public static WRWoodType getWoodType(Block block) {
        for (WRWoodType type : ModWoodTypes.VALUES) {
            if (matches(block, type.CHEST) || matches(block, type.TRAPPED_CHEST)) {
                return type;
            }
        }
        return ModWoodTypes.APPLE;
    }

    private static boolean matches(Block block, Supplier<? extends Block> supplier) {
        return block == supplier.get();
    }
}
