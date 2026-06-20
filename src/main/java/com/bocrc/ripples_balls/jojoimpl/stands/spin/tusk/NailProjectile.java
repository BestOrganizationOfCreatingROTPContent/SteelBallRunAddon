package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class NailProjectile extends ModdedProjectileEntity {

    private int spinCharge;

    private int hits;

    private boolean isGoldenRectangle;

    public NailProjectile(EntityType<? extends NailProjectile> type, Level level) {
        super(type, level);
        this.spinCharge = 0;
        this.isGoldenRectangle = false;
        hits = 0;
    }

    public NailProjectile(LivingEntity shooter, Level level, NailData.Nail nail) {
        super(AddonEntityTypes.NAIL.get(), shooter, level);
        this.spinCharge = nail.getSpinCharge();
        this.isGoldenRectangle = nail.isGoldenRectangle();
        this.hits = Math.round((float) spinCharge / 10);
        if (isGoldenRectangle) this.hits ++;
    }

    @Override
    protected void breakProjectile(ActionTarget.TargetType targetType, HitResult hitTarget) {
        if (hits > 0){
            hits--;
        }
        else {
            super.breakProjectile(targetType, hitTarget);
        }
    }
    @Override
    public int ticksLifespan() {
        return 200;
    }

    @Override
    protected float getBaseDamage() {
        return 0.5F;
    }

    @Override
    protected float getDamageAmount() {
        return (this.spinCharge/10F) + getBaseDamage();
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return isGoldenRectangle ? 50 : (spinCharge/20F);
    }

    @Override
    public boolean standDamage() {
        return true;
    }
}
