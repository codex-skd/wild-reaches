package com.skd.wildreaches.common.item.dispenser;

import com.skd.wildreaches.common.item.BottledEntityItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

import org.jetbrains.annotations.NotNull;

public final class BottledEntityDispenserBehavior extends DefaultDispenseItemBehavior {
    @NotNull
    @Override
    protected ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack bottle) {
        Item item = bottle.getItem();
        if (!(item instanceof BottledEntityItem<?> bottledEntityItem)) {
            return bottle;
        }

        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos spawnPos = source.pos().relative(facing);

        Entity entity = bottledEntityItem.type.get().spawn(level, bottle, null, spawnPos, EntitySpawnReason.DISPENSER, facing != Direction.UP, false);
        if (entity instanceof LivingEntity livingEntity) {
            BottledEntityItem.initReleasedEntity(livingEntity, bottle);
        }

        return new ItemStack(Items.GLASS_BOTTLE);
    }
}
