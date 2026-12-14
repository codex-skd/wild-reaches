// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.common.entity;

import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModWoodTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class WRBoat extends Boat {
    private static final EntityDataAccessor<String> WOOD_TYPE =
            SynchedEntityData.defineId(WRBoat.class, EntityDataSerializers.STRING);

    public WRBoat(EntityType<? extends Boat> type, Level level, Supplier<Item> dropItem) {
        super(type, level, dropItem);
        this.blocksBuilding = true;
    }

    public WRBoat(Level level, double x, double y, double z) {
        this(ModWoodTypes.APPLE.BOAT_TYPE.get(), level, () -> ModWoodTypes.APPLE.BOAT.get());
        this.setPos(x, y, z);
        this.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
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
    protected void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("WoodType", this.entityData.get(WOOD_TYPE));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        compound.getString("WoodType").ifPresent(value -> this.entityData.set(WOOD_TYPE, value));
    }

    public void setWoodType(WRWoodType type) {
        this.entityData.set(WOOD_TYPE, type.name);
    }

    public WRWoodType getWoodType() {
        return ModWoodTypes.byName(this.entityData.get(WOOD_TYPE));
    }
}
