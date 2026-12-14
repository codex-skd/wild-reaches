// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.block.plant;

import com.skd.wildreaches.lib.registry.BlockEntry;

import com.skd.wildreaches.lib.util.ItemUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.ItemAbilities;

public class SweetPeasBlock extends VineBlock {
    public static final BooleanProperty CUT = BooleanProperty.create("cut");

    public SweetPeasBlock() {
        super(Properties.ofFullCopy(Blocks.VINE).setId(BlockEntry.currentId()));
        registerDefaultState(super.defaultBlockState().setValue(CUT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CUT);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(CUT)) {
            super.randomTick(state, level, pos, random);
        }
    }

    public BlockState getConnections(BlockState state, BlockGetter blockReader, BlockPos pos) {
        BlockPos blockpos = pos.above();
        if (state.getValue(UP)) {
            state = state.setValue(UP, isAcceptableNeighbour(blockReader, blockpos, Direction.DOWN));
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty property = getPropertyForFace(direction);
            if (state.getValue(property)) {
                boolean attached;
                if (isAcceptableNeighbour(blockReader, pos.relative(direction), direction)) {
                    attached = true;
                } else {
                    BlockState vineAbove = blockReader.getBlockState(pos.above());
                    attached = vineAbove.is(this) && !vineAbove.getValue(CUT) && vineAbove.getValue(property);
                }

                state = state.setValue(property, attached);
            }
        }

        return state;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(CUT) && stack.canPerformAction(ItemAbilities.SHEARS_CARVE)) {
            BlockState newState = state.setValue(CUT, true);
            world.setBlockAndUpdate(pos, newState);

            world.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.5F, 1F);
            ItemUtil.damageHeldItem(player, hand);

            return (world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
        }

        return super.useItemOn(stack, state, world, pos, player, hand, hit);
    }
}
