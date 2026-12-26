// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity;

import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WRBoat extends Boat {
    private static final EntityDataAccessor<String> WOOD_TYPE =
            SynchedEntityData.defineId(WRBoat.class, EntityDataSerializers.STRING);

    public WRBoat(EntityType<WRBoat> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public WRBoat(Level level, double x, double y, double z) {
        this(ModEntities.BOAT.get(), level);
        this.setPos(x, y, z);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WOOD_TYPE, ModWoodTypes.APPLE.name);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("WoodType", this.entityData.get(WOOD_TYPE));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("WoodType")) {
            this.entityData.set(WOOD_TYPE, compound.getString("WoodType"));
        }
    }

    public void setWoodType(WRWoodType type) {
        this.entityData.set(WOOD_TYPE, type.name);
    }

    public WRWoodType getWoodType() {
        return ModWoodTypes.byName(this.entityData.get(WOOD_TYPE));
    }

    @Override
    public Item getDropItem() {
        WRWoodType woodType = getWoodType();
        return woodType != null ? woodType.BOAT.get() : Items.OAK_BOAT;
    }
}
