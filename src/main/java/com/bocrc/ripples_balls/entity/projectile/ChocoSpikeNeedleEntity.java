package com.bocrc.ripples_balls.entity.projectile;

import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class ChocoSpikeNeedleEntity extends ModdedProjectileEntity {
	public ChocoSpikeNeedleEntity(EntityType<? extends ChocoSpikeNeedleEntity> type, Level level) {
		super(type, level);
		setNoGravity(true);
	}

	@Override
	public int ticksLifespan() {
		return 40;
	}

	@Override
	protected float getBaseDamage() {
		return 0.8f;
	}

	@Override
	protected float getMaxHardnessBreakable() {
		return -1;
	}

	@Override
	public boolean standDamage() {
		return false;
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		return !(entity instanceof Projectile) && super.canHitEntity(entity);
	}
}
