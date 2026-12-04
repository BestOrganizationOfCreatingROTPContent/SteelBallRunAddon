package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.input.ClientsideAim;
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
import net.minecraft.world.entity.LivingEntity;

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
    public boolean isAbilityAvailable(Power<?> context) {
        return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) >= 1
                && (ActDataStandEffect.currentAct(StandPower.get(context.getUser())) != 2 || hasWormholes(context.getUser()));
    }

    public static boolean hasWormholes(LivingEntity user) {
        var standPower = StandPower.get(user);
        return standPower != null && standPower.getCurTypeData() != null
                && standPower.getCurTypeData().isSkillUnlocked("create_wormhole");
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        ConditionCheck goldenRatio = goldenRatioCheck(context.getUser());
        if (!goldenRatio.positive()) return goldenRatio;
        int act = ActDataStandEffect.currentAct(StandPower.get(context.getUser()));
        if (act >= 3) return super.checkSpecificConditions(context);

        NailData nails = context.getUser().getData(AddonDataAttachmentTypes.NAILS.get());
        return nails.goldenNails() >= (act == 2? 2: 1)? ConditionCheck.createNegative(Component.translatable("ripples_balls.message.golden_nails_charged"))
                : !nails.hasPlainNailToShoot()? ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"))
                : super.checkSpecificConditions(context);
    }

    public static ConditionCheck goldenRatioCheck(LivingEntity user) {
        if (user == null || !TuskPowerType.hasSpin(user)) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.need_spin"));
        }
        var aim = user.level().isClientSide() ? ClientsideAim.playerAim : LivingComponentAction.getAim(user);
        if (aim == null || aim.getTarget() == null) {
            return ConditionCheck.NEGATIVE;
        }
        ActionTarget aimTarget = aim.getTarget();
        if ((!SpinUtil.isBlockGoldenRatioExample(user.level(), aimTarget.getBlockPos())
                && !SpinUtil.isEntityGoldenRatioExample(aimTarget.getEntity()))) {
            return ConditionCheck.createNegative(Component.translatable(RipplesAddon.MOD_ID + ".warnings.no_golden_ratio_reference"));
        }
        return ConditionCheck.POSITIVE;
    }

    public static class TuskGoldenRectangleAction extends EntityActionInstance {
        public TuskGoldenRectangleAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            StandPower power = StandPower.get(getPowerUser());
            if (ActDataStandEffect.currentAct(power) < 3) {
                getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get()).chargeNextWithGoldenRatio(1);
                return;
            }
            if (!level().isClientSide()) {
                var actData = ActDataStandEffect.get(power);
                if (actData != null && !actData.infiniteRotationCharge) {
                    actData.infiniteRotationCharge = true;
                    actData.resync();
                }
            }
        }
    }
}
