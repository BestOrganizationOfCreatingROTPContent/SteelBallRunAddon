package com.bocrc.ripples_balls.jojoimpl.stands.catchtr.core;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.CatchTheAbility;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class RainBladeEntity extends ModdedProjectileEntity implements ItemSupplier {
    protected ItemStack rainBlade;
    private float damage = 4;
    private float range = 13;
    public RainBladeEntity(EntityType<? extends ModdedProjectileEntity> type,  Level level) {
        super(type, level);
    }


    public RainBladeEntity(LivingEntity shooter, Level level, ItemStack stack){
        super(AddonEntityTypes.RAIN_KNIFE.get(),shooter,level);
        rainBlade = stack;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && !CatchTheAbility.isInRain(this)) {
            discard();
        }
    }

    @Override
    protected void afterEntityHit(EntityHitResult entityRayTraceResult, boolean entityHurt) {
        super.afterEntityHit(entityRayTraceResult, entityHurt);
        if(powerUser != null){
            StandPower standPower = StandPower.get(powerUser);
            if(standPower != null){
                standPower.addExp(.2F);
            }
        }
    }

    @Override
    public int ticksLifespan() {
        return 300;
    }

    @Override
    protected float getBaseDamage() {
        return damage;
    }


    public void setRange(float range) {
        this.range = range;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        damage = nbt.getFloat("damage");
        range = nbt.getFloat("range");
    }


    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("damage",damage);
        nbt.putFloat("range",range);
    }

    @Override
    public ItemStack getItem() {
        if(rainBlade == null) return AddonItems.RAIN_BLADE.toStack();
        return rainBlade;
    }
}
