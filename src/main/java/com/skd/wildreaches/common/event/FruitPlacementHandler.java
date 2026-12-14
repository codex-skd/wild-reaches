// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.block.fruit.AbstractFruitBlock;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModItems;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class FruitPlacementHandler {
    @SubscribeEvent
    public static boolean onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getFace() != Direction.DOWN) {
            return false;
        }

        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack heldStack = player.getItemInHand(hand);
        BlockPos pos = event.getPos();
        Level level = event.getLevel();
        Block block = level.getBlockState(pos).getBlock();

        BlockState fruit = null;
        if (heldStack.getItem() == Items.APPLE
                && (block == ModWoodTypes.APPLE.LEAVES.get() || block == ModWoodTypes.APPLE.BLOSSOMING_LEAVES.get())) {
            fruit = ModBlocks.APPLE.defaultBlockState();
        } else if (heldStack.getItem() == ModItems.HAZELNUT.get() && block == ModWoodTypes.HAZEL.LEAVES.get()) {
            fruit = ModBlocks.HAZELNUT.defaultBlockState();
        }

        if (fruit != null && level.getBlockState(pos.below()).isAir()) {
            level.setBlock(pos.below(), fruit.setValue(AbstractFruitBlock.AGE, 7), 2);
            if (!player.isCreative()) {
                heldStack.shrink(1);
            }
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            event.setUseBlock(Result.DENY);
            event.setCancellationResult(InteractionResult.CONSUME);
            return true;
        }
        return false;
    }
}
