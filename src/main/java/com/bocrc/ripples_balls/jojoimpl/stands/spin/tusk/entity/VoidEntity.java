package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// Damaging wormhole
public class VoidEntity extends DamagingEntity {
    public VoidEntity(EntityType<? extends DamagingEntity> entityType, @Nullable LivingEntity owner, Level level) {
        super(entityType, owner, level);
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    public VoidEntity(EntityType<VoidEntity> entityType, Level level) {
        super(entityType, level);
        standSkin = new StandSkinPath(AddonStands.TUSK.getId(), Optional.empty());
    }

    @Override
    public int ticksLifespan() {
        return 100;
    }

    @Override
    protected float getBaseDamage() {
        return 4;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return true;
    }
}
