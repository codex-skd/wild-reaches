// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.wildreaches.common.blockentity.WRChestBlockEntity;
import com.skd.wildreaches.common.blockentity.WRTrappedChestBlockEntity;
import com.skd.wildreaches.common.block.woodset.chest.WRChestBlock;
import com.skd.wildreaches.common.block.woodset.chest.WRTrappedChestBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class WRChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final WRChestItemRenderer INSTANCE = new WRChestItemRenderer();

    public WRChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        Block block = blockItem.getBlock();
        try {
            WRChestRenderer.inventoryBlock = block;
            if (block instanceof WRTrappedChestBlock) {
                WRTrappedChestBlockEntity be = new WRTrappedChestBlockEntity(BlockPos.ZERO, block.defaultBlockState());
                Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(be, poseStack, buffer, packedLight, packedOverlay);
            } else if (block instanceof WRChestBlock) {
                WRChestBlockEntity be = new WRChestBlockEntity(BlockPos.ZERO, block.defaultBlockState());
                Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(be, poseStack, buffer, packedLight, packedOverlay);
            }
        } finally {
            WRChestRenderer.inventoryBlock = null;
        }
    }
}
