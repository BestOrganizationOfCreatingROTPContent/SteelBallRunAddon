package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity{


    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "getVisibilityPercent", at=@At("RETURN"),cancellable = true)
    private void onVisibility(Entity entity, CallbackInfoReturnable<Double> cir){
        ItemStack itemStack =  this.getItemBySlot(EquipmentSlot.HEAD);
        double prev = cir.getReturnValue();
        if(itemStack.get(AddonItemComponents.MEAT_MASK) != null ){
            MeatMaskComponent data = itemStack.get(AddonItemComponents.MEAT_MASK);
            if(data.isHostile()){
                prev *= .05;
            }
        }
        cir.setReturnValue(prev);
    }

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    @Shadow
    @javax.annotation.Nullable
    public abstract AttributeInstance getAttribute(Holder<Attribute> attribute);

    //Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z


    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "HEAD"), argsOnly = true, index = 1)
    protected MobEffectInstance modifyEffectByAttribute(MobEffectInstance effectInstance) {
        if (!effectInstance.getEffect().value().isBeneficial()) {
            AttributeInstance instance = this.getAttribute(AddonItems.BASE_NEGATIVE_EFFECTS_DURATION);
            if (instance != null) {
                effectInstance.duration = (int) (effectInstance.getDuration() * instance.getValue());
            }
        }
        return effectInstance;
    }

    @ModifyVariable(method = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V",at = @At(value = "HEAD"),argsOnly = true,index = 1)
    protected float antiHeal(float healing){
        LivingEntity entity = (LivingEntity) ((Object)this);
        if(entity != null){
            StandPower standPower = StandPower.get(entity);
            if(standPower != null && standPower.userStandEffects.getEffectOfType(AddonStandAbilities.RAIN_OVER_HEALING.get()).isPresent()){
                healing*=0;
            }
        }
        return healing;
    }

}
