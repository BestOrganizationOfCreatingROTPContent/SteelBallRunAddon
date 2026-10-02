package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;

import java.util.List;

public class RainJailAbility extends CatchTheAbility{
    public RainJailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,JailRain::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,20);
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null && standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_JAILING.get()).findAny().isPresent()){
            return ConditionCheck.GREEN_HIGHLIGHT;
        }
        return super.checkSpecificConditions(context);
    }

    public static class JailRain extends EntityActionInstance {
        public JailRain(EntityActionType ability) {
            super(ability);
        }


        @Override
        public void actionPerformStart() {
            StandPower power = StandPower.get(performer);
            if(power != null){
                double range = power.getPowerType().getStandStats().rangeMax();
                List<Entity> entities = level().getEntities(performer,performer.getBoundingBox().inflate(range),
                        entity -> level().isRainingAt(entity.blockPosition()) && entity.isAlive() &&
                                entity instanceof LivingEntity && entity != performer);
                if(!entities.isEmpty()){
                    entities.forEach(entity -> {
                        RainJailEffect walkingEffect = AddonStandAbilities.RAIN_JAILING.get().create(level());
                        power.userStandEffects.addEffect(walkingEffect.withTarget(entity));
                    });
                }
            }

        }
    }
}