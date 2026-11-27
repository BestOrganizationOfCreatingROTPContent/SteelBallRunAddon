package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import net.minecraft.world.entity.LivingEntity;

public class MagnifyParticlesAbility extends StandEntityAbility {
    public static int COOLDOWN = 10;

    public MagnifyParticlesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnifyParticles::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            if (power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get()).count() >= MagnifyParticlesEffect.ENTITIES_LIMIT) {
                return ConditionCheck.NEGATIVE;
            }
            LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();

            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType()) &&
                    power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get(), livingEntity).isEmpty()) {
                return super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class MagnifyParticles extends EntityActionInstance {

        public MagnifyParticles(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandEntity stand = performer instanceof StandEntity s ? s : null;
            StandPower power = stand.getUserPower();

            LivingEntity aiming = power.getSummonedStandEntity();

            ActionTarget target = LivingComponentAction.getAim(aiming).getTarget();
            if (target.getEntity() instanceof LivingEntity targetEntity) {
                MagnifyParticlesEffect effect = power.userStandEffects.getOrCreateEffect(AddonStandEffects.EFFECT_MAGNIFY_PARTICLES.get(), targetEntity);
                effect.withStand(power);
                power.consumeStamina(20);
            }
        }

        @Override
        public void setPhase(ActionPhase phase, int tick) {
            if (phase == ActionPhase.RECOVERY)
                AbilityCooldownTracker.setCooldown(getPowerUser(), this.ability.getAbilityId(), COOLDOWN);
            super.setPhase(phase, tick);
        }
    }
}
