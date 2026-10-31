package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
    @Shadow
    public abstract boolean wantsToPickUp(ItemStack stack);

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    @Shadow
    public abstract void setItemSlot(EquipmentSlot slot, ItemStack stack);

    @Shadow
    protected abstract void setItemSlotAndDropWhenKilled(EquipmentSlot slot, ItemStack stack);
    @Shadow public abstract LivingEntity getTarget();
    @Shadow public abstract void setTarget(@Nullable LivingEntity target);

    protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V"))
    public void addForceEquipableItems(CallbackInfo ci) {
        if (!level().isClientSide() && isAlive() && !dead && EventHooks.canEntityGrief(level(), this)) {
            List<ItemEntity> items = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.0, 0.0, 1.0), itemEntity -> {
                if (itemEntity.isRemoved()) return false;
                ItemStack item = itemEntity.getItem();
                if (item.isEmpty() || !(item.getItem() instanceof Equipable)) return false;
                return item.get(AddonItemComponents.DETONATIVE) != null;
            });
            for (ItemEntity item : items) {
                EquipmentSlot slot = ((Equipable) item.getItem().getItem()).getEquipmentSlot();
                if (this.getItemBySlot(slot).isEmpty() && this.wantsToPickUp(item.getItem()) && !item.hasPickUpDelay()) {
                    this.setItemSlotAndDropWhenKilled(slot, item.getItem().copyWithCount(1));
                    take(item, 1);
                    onItemPickup(item);
                    item.getItem().shrink(1);
                }
            }
        }
    }

    @Inject(method = "tick",at = @At("HEAD"))
    private void onTick(CallbackInfo callbackInfo){
        SoundInfo info = this.getData(AddonDataAttachmentTypes.SOUNDS_WAE.get());
        if(info.isActive()){
            info.getOptionalOwnerUuid().ifPresent(uuid1 -> {
                if(this.getTarget() != null && getTarget().getUUID().equals(uuid1)){
                    this.setTarget(null);
                }


            });
        }
    }
}
