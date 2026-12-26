package com.skd.wildreaches.client;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.item.WreathItem;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

// Block and item tints ported from Terra Incognita's ColorHandler (GPL-3.0), https://github.com/Azmalent/terra-incognita
@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientColorHandlers {
    public static final int LILYPAD_COLOR = 2129968;

    private static List<Block> foliageTintedBlocks() {
        List<Block> blocks = new ArrayList<>();
        for (WRWoodType type : ModWoodTypes.VALUES) {
            blocks.add(type.LEAVES.get());
        }
        blocks.add(ModWoodTypes.APPLE.BLOSSOMING_LEAVES.get());
        return blocks;
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos)
                        : FoliageColor.get(0.5D, 1.0D),
                foliageTintedBlocks().toArray(Block[]::new));

        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageGrassColor(level, pos)
                        : GrassColor.get(0.5D, 1.0D),
                ModBlocks.FLOWERING_GRASS.get());

        event.register((state, level, pos, tintIndex) -> LILYPAD_COLOR,
                ModBlocks.SMALL_LILY_PAD.get(), ModBlocks.PINK_LOTUS.get(), ModBlocks.WHITE_LOTUS.get(), ModBlocks.YELLOW_LOTUS.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                return FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, WreathItem.DEFAULT_COLOR));
            }
            return -1;
        }, ModItems.WREATH.get());

        List<Block> itemTinted = foliageTintedBlocks();
        itemTinted.add(ModBlocks.FLOWERING_GRASS.get());
        itemTinted.add(ModBlocks.SMALL_LILY_PAD.get());
        event.register((stack, tintIndex) -> event.getBlockColors().getColor(
                        ((BlockItem) stack.getItem()).getBlock().defaultBlockState(), null, null, tintIndex),
                itemTinted.stream().map(Block::asItem).toArray(net.minecraft.world.level.ItemLike[]::new));
    }
}
