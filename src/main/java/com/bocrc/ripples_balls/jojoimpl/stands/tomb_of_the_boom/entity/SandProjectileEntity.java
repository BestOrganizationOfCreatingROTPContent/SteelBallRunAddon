package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.sidecontent.item.tommygun.BulletEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SandProjectileEntity extends BulletEntity {
    public SandProjectileEntity(LivingEntity shooter, Level level) {
        super(AddonEntityTypes.SAND_PROJECTILE.get(), level);
        setOwner(shooter);
        setLivingOwner(shooter);
        setShootingPosOf(shooter);
        setNoGravity(true);
    }

    public SandProjectileEntity(EntityType<? extends SandProjectileEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        applyGravity();
    }

    @Override
    protected float knockbackMultiplier() {
        return 0.1f;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }
}
