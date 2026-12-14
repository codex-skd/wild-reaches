package com.skd.wildreaches.common.item.dispenser;

import com.skd.wildreaches.common.item.BottledEntityItem;
import com.skd.wildreaches.common.item.WRBoatItem;
import com.skd.wildreaches.core.registry.ModBlocks;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModDispenserBehaviors {
    private ModDispenserBehaviors() {
    }

    public static void register() {
        DispenserBlock.registerBehavior(ModBlocks.CALTROPS.asItem(), new CaltropsDispenserBehavior());

        DispenseItemBehavior boatBehavior = new ModBoatDispenserBehavior();
        DispenseItemBehavior bottledBehavior = new BottledEntityDispenserBehavior();
        for (Item item : BuiltInRegistries.ITEM.stream().toList()) {
            if (item instanceof WRBoatItem) {
                DispenserBlock.registerBehavior(item, boatBehavior);
            } else if (item instanceof BottledEntityItem<?>) {
                DispenserBlock.registerBehavior(item, bottledBehavior);
            }
        }
    }
}
