package com.skd.wildreaches.common.item.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

public final class CaltropsDispenserBehavior extends DefaultDispenseItemBehavior {
    @Nonnull
    @Override
    protected ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Position pos = DispenserBlock.getDispensePosition(source);
        Level level = source.level();

        double d0 = pos.x();
        double d1 = pos.y();
        double d2 = pos.z();
        if (direction.getAxis() == Direction.Axis.Y) {
            d1 = d1 - 0.125D;
        } else {
            d1 = d1 - 0.15625D;
        }

        ItemEntity entity = new ItemEntity(level, d0, d1, d2, stack.split(1));
        double d3 = level.getRandom().nextDouble() * 0.1D + 0.2D;
        entity.setDeltaMovement(
                level.getRandom().nextGaussian() * 0.0075D * 6.0D + (double) direction.getStepX() * d3,
                level.getRandom().nextGaussian() * 0.0075D * 6.0D + 0.2D,
                level.getRandom().nextGaussian() * 0.0075D * 6.0D + (double) direction.getStepZ() * d3);
        entity.getPersistentData().putBoolean("dispensed", true);
        level.addFreshEntity(entity);

        return stack;
    }
}
