package com.bocrc.ripples_balls.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class CorpseEntity extends Entity {

    public CorpseEntity(EntityType type, Level level) {
        super(type, level);
    }

    public CorpseEntity(Level level, int x, int y, int z) {
        super(AddonEntityTypes.CORPSE.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {

    }
}
