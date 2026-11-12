package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.network.chat.Component;

public class ChargeNailSpinAbility extends TuskAbility {
    public ChargeNailSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeNailSpinAbility.ChargeNailSpin::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context.getUser() == null || !TuskPowerType.hasSpin(context.getUser())) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.need_spin"));
        }
        return super.checkSpecificConditions(context);
    }


    public static class ChargeNailSpin extends EntityActionInstance {
        public ChargeNailSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            NailData nails = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get());
            for (NailData.Nail nail : nails.getNails()){
                if (nail.nailIsPresent() && nail.getSpinCharge() < NailData.NAIL_MAX_SPIN_CHARGE){
                    nail.consumeSpinCharge(-1);
                }
            }
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.RECOVERY) {
                setPhaseStart(ActionPhase.RECOVERY);
                syncPhaseChanges();
            }
        }
    }
}
