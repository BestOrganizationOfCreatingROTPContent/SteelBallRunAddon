package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.mechanics.JojoDefinitions;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class AbsorbIronAbility extends StandEntityAbility {
    public AbsorbIronAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, AbsorbIronAbility.AbsorbIron::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        if (LivingComponentAction.getAim(power.getUser()) == null || LivingComponentAction.getAim(power.getUser()).getTarget() == null) return ConditionCheck.NEGATIVE;
        ActionTarget aimTarget = LivingComponentAction.getAim(power.getUser()).getTarget();
        if (aimTarget.getEntity() instanceof LivingEntity livingEntity && livingEntity.getHealth() >= livingEntity.getMaxHealth()
                && !(livingEntity instanceof Player player && player.getAbilities().invulnerable)) {
            return ConditionCheck.createNegative("full_health");
        }
        return super.checkSpecificConditions(power);
    }

    public static class AbsorbIron extends EntityActionInstance {
        public AbsorbIron(EntityActionType ability) {
            super(ability);
        }


        @Override
        public void actionTick() {
            if (!level().isClientSide()) {
                StandPower standPower = StandPower.get(performer);
                ActionTarget aimTarget = LivingComponentAction.getAim(performer).getTarget();
                if (aimTarget.getEntity() instanceof LivingEntity livingTarget
                        && JojoDefinitions.canBleed(livingTarget) && curPhaseTick % 3 == 0) {
                    standPower.consumeStamina(-15, true);
                    livingTarget.hurt(performer.damageSources().magic(), 1.0f);
                }
                else if (aimTarget.getBlockPos() != null) {
                    BlockState blockState = level().getBlockState(aimTarget.getBlockPos());
                    if (TotBUtil.blockContainsIron(blockState)) {
                        standPower.consumeStamina(-3, true);
                    }
                }
            }
        }
    }
}
