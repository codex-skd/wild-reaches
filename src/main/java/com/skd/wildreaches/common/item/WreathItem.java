// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item;

import com.skd.wildreaches.core.registry.ModArmorMaterials;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.NotNull;

public class WreathItem extends ArmorItem {
    public static final int DEFAULT_COLOR = DyeColor.YELLOW.getFireworkColor();

    public WreathItem(Properties properties) {
        super(ModArmorMaterials.FLOWERS.getHolder().orElseThrow(), Type.HELMET, properties.durability(64));
    }

    @Override
    public @NotNull ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(DEFAULT_COLOR, false));
        return stack;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, @NotNull ItemStack repair) {
        return false;
    }
}
