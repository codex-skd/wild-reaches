// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.common.woodtype.AppleWoodType;
import com.skd.wildreaches.common.woodtype.HazelWoodType;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

public class ModWoodTypes {
    public static final AppleWoodType APPLE = new AppleWoodType("apple", ModTreeGrowers.APPLE, MapColor.WOOD, MapColor.TERRACOTTA_ORANGE);
    public static final HazelWoodType HAZEL = new HazelWoodType("hazel", ModTreeGrowers.HAZEL, MapColor.WOOD, MapColor.COLOR_BROWN);
    public static final WRWoodType LARCH = new WRWoodType("larch", ModTreeGrowers.LARCH, MapColor.WOOD, MapColor.WOOD);
    public static final WRWoodType GINKGO = new WRWoodType("ginkgo", ModTreeGrowers.GINKGO, MapColor.WOOD, MapColor.COLOR_LIGHT_GREEN);

    public static final List<WRWoodType> VALUES = List.of(APPLE, HAZEL, LARCH, GINKGO);

    public static void init() {
        // Forces static initialization before registry events are fired.
    }

    public static WRWoodType byName(String name) {
        for (WRWoodType type : VALUES) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return APPLE;
    }

    public static boolean onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) {
            return false;
        }

        var player = event.getEntity();
        var level = event.getLevel();
        var pos = event.getPos();
        var stack = event.getItemStack();

        if (player.isSpectator()) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        BlockState result;
        Holder<SoundEvent> sound;

        if (stack.is(ItemTags.AXES)) {
            result = strippedState(state);
            sound = SoundEvents.AXE_STRIP;
        } else if (stack.is(ItemTags.SHOVELS)) {
            if (!level.isEmptyBlock(pos.above()) || event.getFace() == net.minecraft.core.Direction.DOWN) {
                return false;
            }
            result = isFloweringGrass(state) ? copyBlockState(state, Blocks.DIRT_PATH) : null;
            sound = SoundEvents.SHOVEL_FLATTEN;
        } else if (stack.is(ItemTags.HOES)) {
            if (!level.isEmptyBlock(pos.above()) || event.getFace() == net.minecraft.core.Direction.DOWN) {
                return false;
            }
            if (isFloweringGrass(state)) {
                result = copyBlockState(state, Blocks.FARMLAND);
            } else if (state.is(ModBlocks.PEAT.get())) {
                result = copyBlockState(state, ModBlocks.TILLED_PEAT.get());
            } else {
                result = null;
            }
            sound = SoundEvents.HOE_TILL;
        } else {
            return false;
        }

        if (result == null) {
            return false;
        }

        if (!level.isClientSide()) {
            level.setBlock(pos, result, 11);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, result));
            level.playSound(null, pos, sound.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.hurtAndBreak(1, player, event.getHand().asEquipmentSlot());
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            }
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        return true;
    }

    private static boolean isFloweringGrass(BlockState state) {
        return state.is(ModBlocks.FLOWERING_GRASS.get());
    }

    private static BlockState strippedState(BlockState state) {
        for (WRWoodType type : VALUES) {
            if (state.is(type.LOG.get())) {
                return type.STRIPPED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
            }

            if (state.is(type.WOOD.get())) {
                return type.STRIPPED_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
            }
        }

        return null;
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
