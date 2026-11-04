package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.phys.Vec3;

// TODO damage mobs that you collide with
// TODO break fragile blocks behind the mount

public class MountDashAbility extends SpinActionAbility {
    public MountDashAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MountDashAbility.HorseDash::new);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if(context.getUser().getVehicle() instanceof Saddleable){
            return super.checkSpecificConditions(context);
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class HorseDash extends EntityActionInstance {
        public HorseDash(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            LivingEntity vehicle = (LivingEntity) performer.getVehicle();
            Vec3 horizontalMovement = vehicle.getDeltaMovement().multiply(3, 0, 3);
            vehicle.setDeltaMovement(vehicle.getDeltaMovement().add(horizontalMovement));
            vehicle.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 3, false, false, false));
            ((SpinActionAbility) this.ability).gainSpinMastery(performer, 1f);
        }
    }
}
