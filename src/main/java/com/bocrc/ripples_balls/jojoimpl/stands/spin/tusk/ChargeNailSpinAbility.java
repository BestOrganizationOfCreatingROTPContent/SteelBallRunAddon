package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinPowerType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;

public class ChargeNailSpinAbility extends TuskAbility {
    public ChargeNailSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeNailSpinAbility.ChargeNailSpin::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    public boolean notInAct4() {
        return true;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        return super.isAbilityAvailable(context) && PlayerPower.get(context.getUser()) != null
                && PlayerPower.get(context.getUser()).getPowerType() instanceof SpinPowerType;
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
