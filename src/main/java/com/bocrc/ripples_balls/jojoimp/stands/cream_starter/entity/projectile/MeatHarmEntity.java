package com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonTags;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MeatHarmEntity extends ModdedProjectileEntity implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK= SynchedEntityData.defineId(MeatHarmEntity.class, EntityDataSerializers.ITEM_STACK);;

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

    public void setItem(ItemStack stack) {
        this.getEntityData().set(DATA_ITEM_STACK, stack.copyWithCount(1));
    }


    @Override
    public ItemStack getItem() {
        return this.getEntityData().get(DATA_ITEM_STACK);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM_STACK, new ItemStack(this.getDefaultItem()));
        super.defineSynchedData(builder);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if(this.getItem().getItem() != Items.AIR){
            compound.put("Item", this.getItem().save(this.registryAccess()));
        }
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Item", 10)) {
            this.setItem(ItemStack.parse(this.registryAccess(), compound.getCompound("Item")).orElseGet(() -> {
                return new ItemStack(this.getDefaultItem());
            }));
        } else {
            this.setItem(new ItemStack(this.getDefaultItem()));
        }

    }

    protected Item getDefaultItem() {
        return Items.AIR;
    }
}
