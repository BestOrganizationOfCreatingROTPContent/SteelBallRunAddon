package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityStoppableSoundInstance;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

public class ChargeNailSpinAbility extends TuskAbility {
    public ChargeNailSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeNailSpinAbility.ChargeNailSpin::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 4);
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
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }


    public static class ChargeNailSpin extends EntityActionInstance {
        public ChargeNailSpin(EntityActionType ability) {
            super(ability);
        }

        private boolean _soundPlayed;

        @Override
        public void actionTick() {
            if (level().isClientSide() && getPhase() == ActionPhase.PERFORM && !_soundPlayed) {
                _soundPlayed = true;
                playChargeSound(AddonSoundEvents.TUSK_CHARGE.get(), false);
                playChargeSound(AddonSoundEvents.TUSK_CHARGE_LOOP.get(), true);
            }
            NailData nails = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get());
            for (NailData.Nail nail : nails.getNails()){
                if (nail.nailIsPresent() && nail.getSpinCharge() < NailData.NAIL_MAX_SPIN_CHARGE){
                    nail.consumeSpinCharge(-1);
                }
            }
            PlayerPower.getPowerData(getPowerUser(), AddonPlayerPowers.SPIN).ifPresent(spin -> spin.consumeBodySpin(-0.5F));
        }

        private void playChargeSound(SoundEvent sound, boolean looping) {
            ClientsideSoundsHelper.playNonVanillaClassSound(new EntityStoppableSoundInstance(
                    ClientsideSoundsHelper.withStandSkin(sound, StandPower.get(getPowerUser())), getPowerUser().getSoundSource(),
                    1, 1, looping, getPowerUser(), getPowerUser().getRandom().nextLong(), this::chargeStopped));
        }

        private boolean chargeStopped() {
            return getPhase() != ActionPhase.PERFORM || LivingComponentAction.getCurEntityAction(performer) != this;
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
