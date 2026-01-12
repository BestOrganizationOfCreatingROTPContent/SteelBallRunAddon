package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.github.standobyte.jojo.mc.entity.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.util.damage.DamageUtil;
import com.github.standobyte.jojo.util.damage.RipplesModifiedDamageSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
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

public class MeatHarmEntity extends ModdedProjectileEntity {
    private ItemStack effect = ItemStack.EMPTY;
    public MeatHarmEntity(EntityType<? extends MeatHarmEntity> type, Level level) {
        super(type, level);
    }

    public MeatHarmEntity(LivingEntity owner, Level level){
        super(AddonEntityTypes.MEAT_HARM.get(), owner,level);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if(!entity.getType().is(AddonTags.EntityTypes.NO_MEAT)){
            return super.canHitEntity(entity);
        }
        return false;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityRayTraceResult) {
        super.onHitEntity(entityRayTraceResult);
        if(entityRayTraceResult.getEntity() instanceof  LivingEntity livingEntity){

            if(this.getItem().getItem() instanceof PotionItem){
                RipplesAddon.getLogger().debug("Stack {}", this.getItem());
                CreamStarterUtil.applyEffects(this.getOwner(),livingEntity,getItem());
            }
        }
    }

    @Override
    protected DamageSource getDamageSource(LivingEntity owner) {
        ResourceKey<DamageType> damageTypeKey = AddonDamageType.ROTTEN;
        Vec3 damagePosition = null;
        DamageSource damageSource = new DamageSource(DamageUtil.type(level(), damageTypeKey), this, owner, damagePosition);
        RipplesModifiedDamageSource knockback = (RipplesModifiedDamageSource) damageSource;
        knockback.jojo_ripples$modifyKnockback(0, .35F);
        return damageSource;
    }

    @Override
    public int ticksLifespan() {
        return 30;
    }

    @Override
    protected float getBaseDamage() {
        return 4F;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public boolean standDamage() {
        return false;
    }


    public void setItem(ItemStack stack){
        this.effect = stack;
    }

    public ItemStack getItem(){
        return this.effect;
    }


}
