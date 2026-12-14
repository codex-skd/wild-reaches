// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.common.woodtype.AppleWoodType;
import com.skd.wildreaches.common.woodtype.HazelWoodType;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class ModWoodTypes {
    public static final AppleWoodType APPLE = new AppleWoodType("apple", ModTreeGrowers.APPLE, MapColor.WOOD, MapColor.TERRACOTTA_ORANGE);
    public static final HazelWoodType HAZEL = new HazelWoodType("hazel", ModTreeGrowers.HAZEL, MapColor.WOOD, MapColor.COLOR_BROWN);
    public static final WRWoodType LARCH = new WRWoodType("larch", ModTreeGrowers.LARCH, MapColor.WOOD, MapColor.WOOD);
    public static final WRWoodType GINKGO = new WRWoodType("ginkgo", ModTreeGrowers.GINKGO, MapColor.WOOD, MapColor.COLOR_LIGHT_GREEN);

    public static final List<WRWoodType> VALUES = List.of(APPLE, HAZEL, LARCH, GINKGO);

    public static void init() {
        UseBlockCallback.EVENT.register(ModWoodTypes::onBlockToolModification);
    }

    public static WRWoodType byName(String name) {
        for (WRWoodType type : VALUES) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return APPLE;
    }

    public static InteractionResult onBlockToolModification(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        BlockState state = level.getBlockState(hit.getBlockPos());
        Block block = state.getBlock();
        BlockState finalState = null;
        net.minecraft.sounds.SoundEvent sound = null;

        if (stack.is(ItemTags.AXES)) {
            for (WRWoodType type : VALUES) {
                if (state.is(type.LOG.get())) {
                    finalState = type.STRIPPED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
                    sound = SoundEvents.AXE_STRIP;
                    break;
                }

                if (state.is(type.WOOD.get())) {
                    finalState = type.STRIPPED_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
                    sound = SoundEvents.AXE_STRIP;
                    break;
                }
            }
        } else if (stack.is(ItemTags.SHOVELS)) {
            if (!level.isEmptyBlock(hit.getBlockPos().above()) && block == ModBlocks.FLOWERING_GRASS.get()) {
                return InteractionResult.PASS;
            }

            if (block == ModBlocks.FLOWERING_GRASS.get()) {
                finalState = copyBlockState(state, Blocks.DIRT_PATH);
                sound = SoundEvents.SHOVEL_FLATTEN;
            }
        } else if (stack.is(ItemTags.HOES)) {
            if (!level.isEmptyBlock(hit.getBlockPos().above())) {
                return InteractionResult.PASS;
            }

            if (block == ModBlocks.FLOWERING_GRASS.get()) {
                finalState = copyBlockState(state, Blocks.FARMLAND);
                sound = SoundEvents.HOE_TILL;
            } else if (block == ModBlocks.PEAT.get()) {
                finalState = copyBlockState(state, ModBlocks.TILLED_PEAT.get());
                sound = SoundEvents.HOE_TILL;
            }
        }

        if (finalState == null) {
            return InteractionResult.PASS;
        }

        level.setBlockAndUpdate(hit.getBlockPos(), finalState);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        if (sound != null) {
            level.playSound(null, hit.getBlockPos(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return InteractionResult.SUCCESS;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState copyBlockState(BlockState source, Block target) {
        BlockState outState = target.defaultBlockState();
        for (Property property : source.getProperties()) {
            if (outState.hasProperty(property)) {
                outState = outState.setValue(property, source.getValue(property));
            }
        }

        return outState;
    }
}
