// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item.dispenser;

import com.skd.wildreaches.common.entity.WRBoat;
import com.skd.wildreaches.common.item.WRBoatItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;

public final class ModBoatDispenserBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

    @Override
    @NotNull
    public ItemStack execute(BlockSource source, @NotNull ItemStack stack) {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        ServerLevel level = source.level();
        Vec3 center = source.center();

        double offset = 0.5625D + (double) EntityType.BOAT.getWidth() / 2.0D;
        double x = center.x() + (double) direction.getStepX() * offset;
        double y = center.y() + (double) direction.getStepY() * 1.125F;
        double z = center.z() + (double) direction.getStepZ() * offset;
        BlockPos pos = source.pos().relative(direction);

        WRBoatItem item = (WRBoatItem) stack.getItem();
        WRBoat boat = new WRBoat(level, x, y, z);

        double adjustY;
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            adjustY = 1.0D;
        } else {
            if (!level.getBlockState(pos).isAir() || !level.getFluidState(pos.below()).is(FluidTags.WATER)) {
                return this.defaultDispenseItemBehavior.dispense(source, stack);
            }
            adjustY = 0.0D;
        }

        boat.setWoodType(item.getWoodType());
        boat.setYRot(direction.toYRot());
        EntityType.createDefaultStackConfig(level, stack, null).accept(boat);
        boat.setPos(x, y + adjustY, z);
        level.addFreshEntity(boat);
        stack.shrink(1);
        return stack;
    }

    @Override
    protected void playSound(BlockSource source) {
        source.level().levelEvent(1000, source.pos(), 0);
    }
}
