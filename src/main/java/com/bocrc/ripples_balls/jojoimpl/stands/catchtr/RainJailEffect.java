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
        if(userPower != null) userPower.consumeStamina(.6F, true);

        if(userPower == null || !(getTarget() instanceof LivingEntity target) || !(getStandUser() instanceof LivingEntity user)){
            if(!level.isClientSide) this.remove();
            return;
        }

        if(!level.isClientSide && (tickCount > 200 || !target.isAlive() || user.distanceTo(target) > userPower.getPowerType().getStandStats().rangeMax() * 1.5
                || !CatchTheAbility.isInRain(target) || !userPower.isSummoned() || userPower.getStamina() < 5)){
            this.remove();
            return;
        }

        if(level.isClientSide || target.invulnerableTime > 10) return;
        Vec3 move = target.getKnownMovement().multiply(1, target.onGround()? 0: 1, 1);
        if(move.lengthSqr() > .0004){
            DamageSource damageSource = new DamageSource(DamageUtil.type(level, AddonDamageType.RAIN), user, user, null);
            ((DamageSourceModified) damageSource).jojo_ripples$modifyKnockback(0, .35F);
            if(target.hurt(damageSource, 1 + (float) Math.min(move.length(), 1) * 3)){
                userPower.addExp(.05F);
            }
        }

    }

    @Override
    protected void stop() {

    }
}