package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity;

import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

// Damaging wormhole
public class VoidEntity extends DamagingEntity {
    public VoidEntity(EntityType<? extends DamagingEntity> entityType, @Nullable LivingEntity owner, Level level) {
        super(entityType, owner, level);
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
