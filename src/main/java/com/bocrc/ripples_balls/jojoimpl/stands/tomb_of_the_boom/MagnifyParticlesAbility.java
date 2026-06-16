package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class MagnifyParticlesAbility extends EntityActionAbility {
    public MagnifyParticlesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MagnifyParticles::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        ActionTarget target = HitResultUtil.clipEntityLook(context.getUser(), e -> e instanceof LivingEntity, 0);
        if (target.getType().equals(ActionTarget.TargetType.ENTITY)) {
            return super.checkSpecificConditions(context);
        } else
            return ConditionCheck.NEGATIVE;
    }

    public static class MagnifyParticles extends EntityActionInstance {

        public MagnifyParticles(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            ActionTarget target = HitResultUtil.clipEntityLook(this.getPerformer(), e -> e instanceof LivingEntity, 0);
            LivingEntity targetEntity = (LivingEntity) target.getEntity();
            if (targetEntity != null) {
                targetEntity.push(new Vec3(0.0, 1.0, 0.0));
            }
        }
    }
}
