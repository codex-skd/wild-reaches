// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WRServerConfig;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CaltropsBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D);
    private static final float STEP_DAMAGE = 2.0F;

    public CaltropsBlock() {
        super(BlockBehaviour.Properties.of().setId(BlockEntry.currentId())
                .mapColor(MapColor.METAL)
                .noCollision()
                .instabreak()
                .sound(SoundType.CHAIN));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, net.minecraft.world.level.redstone.Orientation orientation, boolean isMoving) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            ItemStack stack = ModBlocks.CALTROPS.makeStack();

            if (player.addItem(stack)) {
                float pitch = ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F;
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, pitch);

                player.swing(InteractionHand.MAIN_HAND);
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }

        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos down = pos.below();
        return level.getBlockState(down).isFaceSturdy(level, down, Direction.UP);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier applier, boolean inside) {
        if (!level.isClientSide() && entity instanceof LivingEntity living && living.onGround()) {
            if (living.hurtServer((ServerLevel) level, ModDamageTypes.caltrops(level), STEP_DAMAGE)) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, (int) (STEP_DAMAGE * 100), 0, false, false));

                if (level.getRandom().nextFloat() < WRServerConfig.caltropsBreakChance.get().floatValue()) {
                    level.destroyBlock(pos, false);
                }
            }
        }
    }
}
