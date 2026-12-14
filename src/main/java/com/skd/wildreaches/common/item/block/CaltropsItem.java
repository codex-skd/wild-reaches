// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item.block;

import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CaltropsItem extends BlockItem {
    public CaltropsItem(Block block, Item.Properties properties) {
        super(block, properties.stacksTo(16));
    }

    private boolean tryPlace(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        BlockState down = level.getBlockState(pos.below());

        if (down.isFaceSturdy(level, pos.below(), Direction.UP) && blockState.is(Blocks.AIR)) {
            level.setBlockAndUpdate(pos, ModBlocks.CALTROPS.get().defaultBlockState());
            return true;
        }

        return false;
    }

    public static void registerItemTicking() {
        // Driven by com.skd.wildreaches.mixin.ItemEntityMixin (equivalent of NeoForge's
        // ItemEntity#tick patch) instead of scanning every entity of the world each tick.
    }

    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (!level.isClientSide() && entity.onGround()) {
            if (entity.getOwner() != null || entity.entityTags().contains("dispensed") || entity.tickCount > 60) {
                if (tryPlace(level, entity.blockPosition())) {
                    entity.getItem().shrink(1);

                    RandomSource random = level.getRandom();
                    float pitch = (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F;
                    level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.CALTROPS_THROWN.get(), SoundSource.BLOCKS, 0.8F, pitch);

                    return true;
                }
            }
        }

        return false;
    }
}
