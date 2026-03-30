package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class MeatHealEntity extends ModdedProjectileEntity {
    public MeatHealEntity(EntityType<? extends MeatHealEntity> type, Level level) {
        super(type, level);
    }

    public MeatHealEntity(LivingEntity owner, Level level){
        super(AddonEntityTypes.MEAT_HEAL.get(), owner,level);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        if(entityRayTraceResult.getEntity() instanceof Skeleton || entityRayTraceResult.getEntity() instanceof Stray ||
                entityRayTraceResult.getEntity() instanceof Bogged){
            if(ticksTrans(this,10)){
                if(!level().isClientSide){
                    AbstractSkeleton skeleton = (AbstractSkeleton) entityRayTraceResult.getEntity();
                    Zombie zombie = new Zombie(level());
                    zombie.copyPosition(skeleton);
                    zombie.yBodyRot = skeleton.yBodyRot;
                    zombie.setItemSlot(EquipmentSlot.HEAD,skeleton.getItemBySlot(EquipmentSlot.HEAD));
                    zombie.setItemSlot(EquipmentSlot.CHEST,skeleton.getItemBySlot(EquipmentSlot.CHEST));
                    zombie.setItemSlot(EquipmentSlot.LEGS,skeleton.getItemBySlot(EquipmentSlot.LEGS));
                    zombie.setItemSlot(EquipmentSlot.FEET,skeleton.getItemBySlot(EquipmentSlot.FEET));
                    zombie.setItemSlot(EquipmentSlot.MAINHAND,skeleton.getItemBySlot(EquipmentSlot.MAINHAND));
                    zombie.setItemSlot(EquipmentSlot.OFFHAND,skeleton.getItemBySlot(EquipmentSlot.OFFHAND));
                    zombie.setHealth(skeleton.getHealth());
                    zombie.setBaby(false);
                    skeleton.remove(RemovalReason.DISCARDED);
                    level().addFreshEntity(zombie);
                    CreamStarterUtil.addProjectileExp(this,.2F);
                }
            }
        }
        if(entityRayTraceResult.getEntity() instanceof SkeletonHorse skeletonHorse){
            if(ticksTrans(this,30)){
                if(!level().isClientSide){
                    ZombieHorse zombieHorse = new ZombieHorse(EntityType.ZOMBIE_HORSE,level());
                    zombieHorse.copyPosition(skeletonHorse);
                    zombieHorse.yBodyRot = skeletonHorse.yBodyRot;
                    zombieHorse.setItemSlot(EquipmentSlot.BODY,skeletonHorse.getItemBySlot(EquipmentSlot.BODY));
                    zombieHorse.setTamed(true);
                    if(skeletonHorse.isSaddled()) zombieHorse.equipSaddle(new ItemStack(Items.SADDLE),skeletonHorse.getSoundSource());
                    skeletonHorse.remove(RemovalReason.DISCARDED);
                    level().addFreshEntity(zombieHorse);
                    CreamStarterUtil.addProjectileExp(this,1F);
                }
            }
        }
        if(!entityRayTraceResult.getEntity().getType().is(AddonTags.EntityTypes.NO_MEAT) && entityRayTraceResult.getEntity() instanceof LivingEntity livingEntity){
            if(!level().isClientSide){
                livingEntity.heal(.5F);
                CreamStarterUtil.addProjectileExp(this,.04F);
            }
        }
        this.breakProjectile(ActionTarget.TargetType.ENTITY, entityRayTraceResult);
    }

    @Override
    public int ticksLifespan() {
        return 20;
    }

    @Override
    protected float getBaseDamage() {
        return 0;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return false;
    }

    protected boolean ticksTrans(MeatHealEntity healEntity, int ticks){
        if(healEntity.getOwner() != null){
            ItemStack cream = CreamStarterUtil.hasCreamStarterOnHand(healEntity.getOwner());
            CreamStarterData data = cream.get(SteelComponents.CREAM_STARTER);
            if(data != null){
                if(data.getHealingTicks() >= ticks){
                    data.setHealingTicks(0);
                    return true;
                }else {
                    data.setHealingTicks(data.getHealingTicks()+1);
                }
            }
        }
        return false;
    }

}
