package com.skd.wildreaches.client;

import com.mojang.serialization.MapCodec;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.item.WreathItem;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

// Block and item tints ported from Terra Incognita's ColorHandler (GPL-3.0), https://github.com/Azmalent/terra-incognita
@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, value = Dist.CLIENT)
public class ClientColorHandlers {
    public static final int LILYPAD_COLOR = 2129968;

    private record Tint(int kind) implements ItemTintSource {
        private static final MapCodec<Tint> WREATH = MapCodec.unit(new Tint(0));
        private static final MapCodec<Tint> FOLIAGE = MapCodec.unit(new Tint(1));
        private static final MapCodec<Tint> GRASS = MapCodec.unit(new Tint(2));
        private static final MapCodec<Tint> LILYPAD = MapCodec.unit(new Tint(3));

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
            return switch (kind) {
                case 0 -> ARGB.opaque(DyedItemColor.getOrDefault(stack, WreathItem.DEFAULT_COLOR));
                case 1 -> FoliageColor.get(0.5D, 1.0D);
                case 2 -> GrassColor.get(0.5D, 1.0D);
                case 3 -> LILYPAD_COLOR;
                default -> -1;
            };
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return switch (kind) {
                case 0 -> WREATH;
                case 1 -> FOLIAGE;
                case 2 -> GRASS;
                default -> LILYPAD;
            };
        }
    }

    static {
        Identifier prefix = Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "wreath");
        ItemTintSources.ID_MAPPER.put(prefix, Tint.WREATH);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "foliage"), Tint.FOLIAGE);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "grass"), Tint.GRASS);
        ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "lilypad"), Tint.LILYPAD);
    }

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
        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return FoliageColor.get(0.5D, 1.0D);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return BiomeColors.getAverageFoliageColor(level, pos);
            }
        }), foliageTintedBlocks().toArray(Block[]::new));

        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return GrassColor.get(0.5D, 1.0D);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos);
            }
        }), ModBlocks.FLOWERING_GRASS.get());

        event.register(List.of(state -> LILYPAD_COLOR),
                ModBlocks.SMALL_LILY_PAD.get(), ModBlocks.PINK_LOTUS.get(), ModBlocks.WHITE_LOTUS.get(), ModBlocks.YELLOW_LOTUS.get());
    }
}
