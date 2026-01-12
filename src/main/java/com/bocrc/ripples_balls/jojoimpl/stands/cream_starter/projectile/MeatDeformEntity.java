package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.github.standobyte.jojo.mc.entity.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.util.target.ActionTarget;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class MeatDeformEntity extends ModdedProjectileEntity {
    private ItemStack effect = ItemStack.EMPTY;
    public MeatDeformEntity(EntityType<? extends MeatDeformEntity> type, Level level) {
        super(type, level);
    }

    public MeatDeformEntity(LivingEntity owner, Level level){
        super(AddonEntityTypes.MEAT_DEFORM.get(), owner,level);
    }


    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        Entity entity = entityRayTraceResult.getEntity();
        if(entity instanceof LivingEntity living){
            if(!level().isClientSide){
                if(Math.abs(this.position().y - (entity.position().y + .25F)) < .5){
                    if(living.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)){
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,living.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getDuration()+20,living.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier(),false,false,false));
                    }else {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,0,false,false,false));
                    }
                }else if(Math.abs(this.position().y  - (entity.position().y + living.getEyeHeight())) < .35F && areTheyLooking(this,living)){
                    if(living.hasEffect(MobEffects.BLINDNESS)){
                        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,living.getEffect(MobEffects.BLINDNESS).getDuration()+20,living.getEffect(MobEffects.BLINDNESS).getAmplifier(),false,false,false));
                    }else {
                        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,20,0,false,false,false));
                    }

                }
                if(entityRayTraceResult.getEntity() instanceof  LivingEntity livingEntity){
                    if(this.getItem().getItem() instanceof PotionItem){
                        CreamStarterUtil.applyEffects(this.getOwner(),livingEntity,getItem());
                    }
                }

            }

        }
        breakProjectile(ActionTarget.TargetType.ENTITY, entityRayTraceResult);
    }

    @Override
    public int ticksLifespan() {
        return 40;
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


    private boolean areTheyLooking(Entity projectile, LivingEntity target) {
        Vec3 projectilePos = projectile.position();
        Vec3 targetPos = target.position();
        Vec3 toProjectile = projectilePos.subtract(targetPos).normalize();
        Vec3 targetView = target.getViewVector(1);
        RipplesAddon.getLogger().debug("Watching? {}", toProjectile.dot(targetView));
        return toProjectile.dot(targetView) > 0.3;
    }

    public void setItem(ItemStack stack){
        this.effect = stack;
    }

    public ItemStack getItem(){
        return this.effect;
    }


}
