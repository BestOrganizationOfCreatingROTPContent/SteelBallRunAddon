package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// Teleporting wormhole
public class WormholeEntity extends Entity implements EntityWithStandSkin {
    LivingEntity owner;
    //todo remove me
    private static final StandSkinPath TEMP_PATH = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());

    public WormholeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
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

    @Override
    public @Nullable StandSkinPath getStandSkinId() {
        return TEMP_PATH;
    }

    @Override
    public void setStandSkinId(StandSkinPath skin) {

    }
}
