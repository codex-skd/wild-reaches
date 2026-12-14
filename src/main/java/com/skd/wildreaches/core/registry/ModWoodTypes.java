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
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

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

    public static void onBlockToolModification(BlockEvent.BlockToolModificationEvent event) {
        ItemAbility action = event.getItemAbility();
        if (action != ItemAbilities.AXE_STRIP && action != ItemAbilities.SHOVEL_FLATTEN && action != ItemAbilities.HOE_TILL) {
            return;
        }

        if (event.isSimulated()) {
            return;
        }

        BlockState state = event.getState();
        Block block = state.getBlock();

        if (action == ItemAbilities.SHOVEL_FLATTEN || action == ItemAbilities.HOE_TILL) {
            if (!event.getLevel().isEmptyBlock(event.getPos().above())) {
                return;
            }

            if (action == ItemAbilities.SHOVEL_FLATTEN) {
                if (block == ModBlocks.FLOWERING_GRASS.get()) {
                    event.setFinalState(copyBlockState(state, Blocks.DIRT_PATH));
                }
                return;
            }

            if (block == ModBlocks.FLOWERING_GRASS.get()) {
                event.setFinalState(copyBlockState(state, Blocks.FARMLAND));
            } else if (block == ModBlocks.PEAT.get()) {
                event.setFinalState(copyBlockState(state, ModBlocks.TILLED_PEAT.get()));
            }
            return;
        }

        for (WRWoodType type : VALUES) {
            if (state.is(type.LOG.get())) {
                event.setFinalState(type.STRIPPED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
                return;
            }

            if (state.is(type.WOOD.get())) {
                event.setFinalState(type.STRIPPED_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
                return;
            }
        }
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
