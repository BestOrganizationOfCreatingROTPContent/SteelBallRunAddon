package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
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

import java.util.UUID;

public class MagnetBindingAbility extends StandEntityAbility {
    public static int COOLDOWN = 10;

    public MagnetBindingAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnetBinding::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();

            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType()) &&
                    livingEntity != power.getUser().level().getEntities().get(power.getUser().getData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID))) {
                boolean targetIsAffected = power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                        .anyMatch(e -> e.target == livingEntity || e.chainedWith == livingEntity);
                return targetIsAffected? ConditionCheck.NEGATIVE: super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class MagnetBinding extends EntityActionInstance {
        public MagnetBinding(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide()) return;
            StandEntity stand = performer instanceof StandEntity s ? s : null;
            StandPower power = stand.getUserPower();

            ActionTarget target = LivingComponentAction.getAim(performer).getTarget();
            if (target.getEntity() instanceof LivingEntity targetEntity) {
                UUID lastTargetId = power.getUser().getData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID);

                if (!lastTargetId.equals(RipplesAddon.DEFAULT_UUID) &&
                        (level().getEntities().get(lastTargetId) instanceof LivingEntity latestTarget &&
                                latestTarget.isAlive() && latestTarget != targetEntity)) {
                    MagnetBindingEffect effect = new MagnetBindingEffect(latestTarget, targetEntity);
                    power.userStandEffects.addEffect(effect);
                    effect.withStand(power);
                    power.consumeStamina(20);
                }
                power.getUser().setData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID, targetEntity.getUUID());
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
