package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.network.chat.Component;

// TODO mastery system that removes the example requirement
public class TuskGoldenRectangleAbility extends TuskAbility {
    public TuskGoldenRectangleAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, TuskGoldenRectangleAction::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        var user = context.getUser();
        if (user == null || !TuskPowerType.hasSpin(user)) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.need_spin"));
        }
        var aim = LivingComponentAction.getAim(user);
        if (aim == null || aim.getTarget() == null) {
            return ConditionCheck.NEGATIVE;
        }
        ActionTarget aimTarget = aim.getTarget();
        if ((!SpinUtil.isBlockGoldenRatioExample(user.level(), aimTarget.getBlockPos())
                && !SpinUtil.isEntityGoldenRatioExample(aimTarget.getEntity()))) {
            return ConditionCheck.createNegative(Component.translatable(RipplesAddon.MOD_ID + ".warnings.no_golden_ratio_reference"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class TuskGoldenRectangleAction extends EntityActionInstance {
        public TuskGoldenRectangleAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                StandPower power = StandPower.get(getPowerUser());
                var actData = ActDataStandEffect.get(power);
                if (actData != null && !actData.infiniteRotationCharge) {
                    actData.infiniteRotationCharge = true;
                    actData.resync();
                }
            }
        }
    }
}
