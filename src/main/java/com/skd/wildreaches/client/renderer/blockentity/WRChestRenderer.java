// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.woodset.chest.WRChestBlock;
import com.skd.wildreaches.common.block.woodset.chest.WRTrappedChestBlock;
import com.skd.wildreaches.common.blockentity.WRChestBlockEntity;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.Calendar;
import java.util.function.Supplier;

public class WRChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T> {
    public static Block inventoryBlock;

    public final ModelPart lid;
    public final ModelPart bottom;
    public final ModelPart lock;
    public final ModelPart leftLid;
    public final ModelPart leftBottom;
    public final ModelPart leftLock;
    public final ModelPart rightLid;
    public final ModelPart rightBottom;
    public final ModelPart rightLock;
    public final boolean isChristmas;

    public WRChestRenderer(BlockEntityRendererProvider.Context context) {
        Calendar calendar = Calendar.getInstance();
        this.isChristmas = calendar.get(Calendar.MONTH) + 1 == 12 && calendar.get(Calendar.DATE) >= 24 && calendar.get(Calendar.DATE) <= 26;

        ModelPart single = context.bakeLayer(ModelLayers.CHEST);
        this.bottom = single.getChild("bottom");
        this.lid = single.getChild("lid");
        this.lock = single.getChild("lock");

        ModelPart left = context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT);
        this.leftBottom = left.getChild("bottom");
        this.leftLid = left.getChild("lid");
        this.leftLock = left.getChild("lock");

        ModelPart right = context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT);
        this.rightBottom = right.getChild("bottom");
        this.rightLid = right.getChild("lid");
        this.rightLock = right.getChild("lock");
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void render(T tileEntityIn, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level world = tileEntityIn.getLevel();
        boolean flag = world != null;
        BlockState blockstate = flag ? tileEntityIn.getBlockState() : Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        ChestType chesttype = blockstate.hasProperty(ChestBlock.TYPE) ? blockstate.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        Block block = blockstate.getBlock();
        if (block instanceof AbstractChestBlock chestBlock) {
            boolean flag1 = chesttype != ChestType.SINGLE;
            poseStack.pushPose();
            float f = blockstate.getValue(ChestBlock.FACING).toYRot();
            poseStack.translate(0.5D, 0.5D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-f));
            poseStack.translate(-0.5D, -0.5D, -0.5D);

            DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combiner;
            if (flag) {
                combiner = chestBlock.combine(blockstate, world, tileEntityIn.getBlockPos(), true);
            } else {
                combiner = DoubleBlockCombiner.Combiner::acceptNone;
            }

            float f1 = combiner.<Float2FloatFunction>apply(ChestBlock.opennessCombiner((LidBlockEntity) tileEntityIn)).get(partialTicks);
            f1 = 1.0F - f1;
            f1 = 1.0F - f1 * f1 * f1;
            int i = combiner.<Int2IntFunction>apply(new BrightnessCombiner<>()).applyAsInt(packedLight);

            Material material = getRenderMaterial(chestBlock, chesttype);
            VertexConsumer vertexConsumer = material.buffer(buffer, RenderType::entityCutout);
            if (flag1) {
                if (chesttype == ChestType.LEFT) {
                    this.render(poseStack, vertexConsumer, this.leftLid, this.leftLock, this.leftBottom, f1, i, packedOverlay);
                } else {
                    this.render(poseStack, vertexConsumer, this.rightLid, this.rightLock, this.rightBottom, f1, i, packedOverlay);
                }
            } else {
                this.render(poseStack, vertexConsumer, this.lid, this.lock, this.bottom, f1, i, packedOverlay);
            }

            poseStack.popPose();
        }
    }

    private Material getRenderMaterial(AbstractChestBlock<?> chestBlock, ChestType type) {
        if (isChristmas) {
            return switch (type) {
                case LEFT -> Sheets.CHEST_XMAS_LOCATION_LEFT;
                case RIGHT -> Sheets.CHEST_XMAS_LOCATION_RIGHT;
                default -> Sheets.CHEST_XMAS_LOCATION;
            };
        }

        WRWoodType woodType = getWoodType(inventoryBlock != null ? inventoryBlock : chestBlock);
        boolean trapped = chestBlock instanceof WRTrappedChestBlock || inventoryBlock instanceof WRTrappedChestBlock;
        ResourceLocation texture = getChestTexture(woodType, type, trapped);
        return new Material(Sheets.CHEST_SHEET, texture);
    }

    public static ResourceLocation getChestTexture(WRWoodType woodType, ChestType type, boolean trapped) {
        String suffix = switch (type) {
            case LEFT -> "left";
            case RIGHT -> "right";
            default -> "single";
        };
        // Textures live at entity/chest/<wood>/[trapped_]<single|left|right>.png
        String base = woodType.name + "/" + (trapped ? "trapped_" : "") + suffix;
        return ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "entity/chest/" + base);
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

    private void render(PoseStack poseStack, VertexConsumer consumer, ModelPart lid, ModelPart lock, ModelPart bottom, float lidAngle, int packedLight, int packedOverlay) {
        lid.xRot = -(lidAngle * ((float) Math.PI / 2F));
        lock.xRot = lid.xRot;
        lid.render(poseStack, consumer, packedLight, packedOverlay);
        lock.render(poseStack, consumer, packedLight, packedOverlay);
        bottom.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
