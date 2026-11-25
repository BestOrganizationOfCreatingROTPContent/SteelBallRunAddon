package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.github.standobyte.jojo.customobjects.DamageSourceModified;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class RainJailEffect extends StandEffectInstance {
    public RainJailEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        needsTarget = true;
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if(userPower != null){
            userPower.consumeStamina(3,true);
            if(userPower.getStamina()<3){this.remove();}
            if(getTarget() instanceof LivingEntity target && getStandUser() instanceof LivingEntity user){
                double distance = userPower.getPowerType().getStandStats().rangeMax();
                if(user.distanceTo(target)>distance || !level.isRainingAt(target.blockPosition()) || !userPower.isSummoned() || userPower.getStamina() < 2){
                    this.remove();
                    return;
                }
                Vec3 move = target.getDeltaMovement().multiply(1,target.onGround()?0:1,1);;
                if(move.length() > 0){
                    ResourceKey<DamageType> damageTypeKey = AddonDamageType.RAIN;
                    Vec3 damagePosition = null;
                    DamageSource damageSource = new DamageSource(DamageUtil.type(level, damageTypeKey), user, user, damagePosition);
                    DamageSourceModified knockback = (DamageSourceModified) damageSource;
                    knockback.jojo_ripples$modifyKnockback(0, .35F);
                    target.hurt(damageSource,0.5f);
                }

            } else {
                this.remove();
            }

        }else {
            this.remove();
        }

    }

    @Override
    protected void stop() {

    }
}