// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.item;

import com.skd.wildreaches.common.entity.IBottleableEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class BottledEntityItem<T extends LivingEntity & IBottleableEntity> extends Item {
    private static final String ENTITY_KEY = "bottled_entity";

    public final Supplier<EntityType<T>> type;
    private final BiConsumer<CompoundTag, List<Component>> tooltipHandler;

    public BottledEntityItem(Supplier<EntityType<T>> type, BiConsumer<CompoundTag, List<Component>> tooltipHandler, Item.Properties properties) {
        super(properties.stacksTo(1));
        this.type = type;
        this.tooltipHandler = tooltipHandler;
    }

    public static <T extends LivingEntity> void setBottledEntity(ItemStack stack, T entity) {
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        entity.saveWithoutId(output);
        CompoundTag nbt = output.buildResult();

        CompoundTag wrapper = new CompoundTag();
        wrapper.put(ENTITY_KEY, nbt);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(wrapper));
    }

    public static CompoundTag getBottledEntity(ItemStack bottle) {
        CustomData customData = bottle.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return new CompoundTag();
        }

        CompoundTag tag = customData.copyTag();
        if (tag.getCompound(ENTITY_KEY).isEmpty()) {
            return new CompoundTag();
        }

        return tag.getCompound(ENTITY_KEY).orElse(new CompoundTag());
    }

    public static void initReleasedEntity(LivingEntity entity, ItemStack bottle) {
        CompoundTag nbt = getBottledEntity(bottle);
        if (!nbt.isEmpty() && entity.level() != null) {
            Vec3 pos = entity.position();
            Vec3 motion = entity.getDeltaMovement();
            float yRot = entity.getYRot();
            float xRot = entity.getXRot();

            ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, entity.level().registryAccess(), nbt);
            entity.load(input);

            entity.setPos(pos);
            entity.setDeltaMovement(motion);
            entity.setYRot(yRot);
            entity.setXRot(xRot);
        }

        if (bottle.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME) != null) {
            entity.setCustomName(bottle.getHoverName());
        }

        ((IBottleableEntity) entity).onReleasedFromBottle();
    }

    @NotNull
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (world.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        ItemStack bottle = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        BlockPos pos1 = pos;
        Direction direction = context.getClickedFace();

        if (!world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) {
            pos1 = pos.relative(direction);
        }

        world.playSound(player, pos1, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        LivingEntity entity = (LivingEntity) type.get().spawn((ServerLevel) world, bottle, context.getPlayer(), pos, EntitySpawnReason.BUCKET, true, !Objects.equals(pos, pos1) && direction == Direction.UP);
        if (entity != null) {
            initReleasedEntity(entity, bottle);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.setItemInHand(context.getHand(), new ItemStack(Items.GLASS_BOTTLE));
            player.swing(context.getHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        }

        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.TooltipContext context, @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> tooltip, @NotNull TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        List<Component> lines = new java.util.ArrayList<>();
        tooltipHandler.accept(getBottledEntity(stack), lines);
        lines.forEach(tooltip);
    }
}
