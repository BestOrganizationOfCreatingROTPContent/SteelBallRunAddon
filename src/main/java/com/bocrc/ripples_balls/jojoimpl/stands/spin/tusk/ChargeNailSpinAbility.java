package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

public class ChargeNailSpinAbility extends TuskAbility {
    public ChargeNailSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeNailSpinAbility.ChargeNailSpin::new);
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
    }
}
