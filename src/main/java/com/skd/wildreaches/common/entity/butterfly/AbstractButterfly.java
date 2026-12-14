// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity.butterfly;

import com.skd.wildreaches.common.entity.IBottleableEntity;
import com.skd.wildreaches.core.registry.ModDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractButterfly extends PathfinderMob implements FlyingAnimal, IBottleableEntity {
    public static final EntityDataAccessor<Float> SIZE_MODIFIER = SynchedEntityData.defineId(AbstractButterfly.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> FROM_BOTTLE = SynchedEntityData.defineId(AbstractButterfly.class, EntityDataSerializers.BOOLEAN);

    protected int flyingTicks = 0;
    protected int underWaterTicks = 0;

    protected float wingRotation = 0.5f;
    protected float targetWingRotation = 0.5f;

    protected AbstractButterfly(EntityType<? extends AbstractButterfly> type, Level world) {
        super(type, world);
        this.blocksBuilding = true;

        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.FIRE, -1.0F);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, -1.0F);
        this.setPathfindingMalus(PathType.COCOA, -1.0F);
        this.setPathfindingMalus(PathType.FENCE, -1.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);

        builder.define(FROM_BOTTLE, false);
        builder.define(SIZE_MODIFIER, 0.7f);
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput tag) {
        super.addAdditionalSaveData(tag);

        tag.putFloat("SizeModifier", getSizeModifier());
        tag.putBoolean("IsFromBottle", isFromBottle());
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput tag) {
        super.readAdditionalSaveData(tag);

        float sizeModifier = tag.getFloatOr("SizeModifier", 0.0F);
        setSizeModifier(sizeModifier > 0 ? sizeModifier : getRandomSizeModifier());

        setFromBottle(tag.getBooleanOr("IsFromBottle", false));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 4.0D)
            .add(Attributes.FLYING_SPEED, 2.4F)
            .add(Attributes.MOVEMENT_SPEED, 0.3F);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        FlyingPathNavigation navigator = new FlyingPathNavigation(this, world);

        navigator.setCanOpenDoors(false);
        navigator.setCanFloat(false);

        return navigator;
    }

    @Override
    public float getWalkTargetValue(@NotNull BlockPos pos, LevelReader level) {
        return level.isEmptyBlock(pos) ? 10.0F : 0.0F;
    }

    protected abstract float getRandomSizeModifier();

    public float getSizeModifier() {
        return entityData.get(SIZE_MODIFIER);
    }

    protected void setSizeModifier(float sizeModifier) {
        entityData.set(SIZE_MODIFIER, sizeModifier);
    }

    public boolean isTired() {
        return false;
    }

    public boolean isLanded() {
        return false;
    }

    public abstract float getWingRotation(float ageInTicks);

    @Override
    protected void customServerAiStep(net.minecraft.server.level.ServerLevel level) {
        super.customServerAiStep(level);

        if (this.isInWater()) {
            this.underWaterTicks++;
            if (this.underWaterTicks > 20) {
                this.hurt(this.damageSources().drown(), 1.0F);
            }
        } else {
            this.underWaterTicks = 0;
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficultyIn, EntitySpawnReason reason, @Nullable SpawnGroupData spawnDataIn) {
        setHomeTo(this.blockPosition(), 22);
        setSizeModifier(getRandomSizeModifier());

        return super.finalizeSpawn(level, difficultyIn, reason, spawnDataIn);
    }

    public abstract Identifier getTexture();

    public boolean canBeLeashed(@NotNull Player player) {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }


    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected void checkFallDamage(double distance, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
        //NO-OP
    }

    @Override
    protected void doPush(@NotNull Entity entity) {
        //NO-OP
    }

    @Override
    protected void pushEntities() {
        //NO-OP
    }


    // TODO: MobType was removed in 1.21.1; arthropod classification is now handled via entity type tags.

    @Nullable
    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource damageSourceIn) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    //IBottleableEntity partial implementation
    @Override
    public void setFromBottle(boolean fromBottle) {
        entityData.set(FROM_BOTTLE, fromBottle);
    }

    @Override
    public boolean isFromBottle() {
        return entityData.get(FROM_BOTTLE);
    }
}
