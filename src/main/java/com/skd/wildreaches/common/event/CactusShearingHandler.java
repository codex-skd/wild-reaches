// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.event;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.core.registry.ModBlocks;
import com.skd.wildreaches.core.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WildReaches.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CactusShearingHandler {
    // Shearing a cactus turns it into a smooth cactus and drops cactus needles (originally CactusBlockMixin#use)
    @SubscribeEvent
    public static boolean onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!WRConfig.Tools.blowpipe.get()) {
            return false;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(Blocks.CACTUS)) {
            return false;
        }

        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack shears = player.getItemInHand(hand);
        if (!shears.is(Tags.Items.TOOLS_SHEAR)) {
            return false;
        }

        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, ModBlocks.SMOOTH_CACTUS.get().defaultBlockState());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.5F, 1.0F);
            Block.popResource(level, pos.relative(event.getFace()), new ItemStack(ModItems.CACTUS_NEEDLE.get(), 1 + level.getRandom().nextInt(2)));
            shears.hurtAndBreak(1, player, (hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND));
        }

        player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        event.setUseBlock(Result.DENY);
        event.setUseItem(Result.DENY);
        event.setCancellationResult((level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER));
        return true;
    }
}
