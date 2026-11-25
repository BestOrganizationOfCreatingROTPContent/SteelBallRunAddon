package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.util.functions.MathUtil;
import com.github.standobyte.jojo.util.functions.StatusEffectUtil;
import com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDHealAbility;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TightenSkinAbility extends SpinActionAbility {
    public TightenSkinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, TightenSkinAbility.TightenSkin::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 1);
        setDefaultPhaseLength(ActionPhase.PERFORM, 100);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        if (getChargedBall(power.getUser()).isEmpty()) return ConditionCheck.NEGATIVE;
        return super.checkSpecificConditions(power);
    }

    //In this case the old system works
    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if(action.getPowerUser() instanceof LivingEntity livingEntity && this.requireSteelBall()){
            switch (getHandBall(livingEntity,this.canBothHands())){
                case 1 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_r"),false);
                }
                case 2 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_l"),false);
                }
                case 3 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_b"),false);
                }
            }
        }
        return super.getEntityAnim(action);
    }

    public static int getHandBall(LivingEntity user, boolean canBoth){
        boolean isInMain = user.getMainHandItem().getItem() instanceof SteelBallItem;
        boolean isInOff = user.getOffhandItem().getItem() instanceof SteelBallItem;
        if(canBoth){
            if(isInMain && isInOff) return 3;
        }
        if(isInMain) return user.getMainArm() == HumanoidArm.RIGHT?1:2;
        if(isInOff) return user.getMainArm() == HumanoidArm.RIGHT?2:1;
        return 0;
    }

    public static class TightenSkin extends SpinAction {
        public TightenSkin(EntityActionType ability) {
            super(ability);
        }

        public CrazyDHealAbility.BleedingTimer bleedingTimer;

        @Override
        public void actionTick() {
            if (getPhase() != ActionPhase.RECOVERY && !level().isClientSide()) {
                ItemStack ball = getChargedBall(performer);
                if (ball.isEmpty()) {
                    startRecovery();
                    return;
                }
                ItemSpinCharge charge = ball.get(AddonItemComponents.SPIN_CHARGE.get()).copy();
                charge.consumeSpinCharge(.5f);
                ball.set(AddonItemComponents.SPIN_CHARGE.get(), charge);
            }
            performer.setDeltaMovement(performer.getDeltaMovement().multiply(0, 1, 0));
            MobEffectInstance bleeding = performer.getEffect(ModStatusEffects.BLEEDING);
            Level level = performer.level();
            if (bleeding != null) {
                if (!level.isClientSide()) {
                    int reduceBleeding = MathUtil.fractionRandomInc(4);
                    if (bleedingTimer == null) bleedingTimer = new CrazyDHealAbility.BleedingTimer();
                    StatusEffectUtil.reduceEffect(performer, ModStatusEffects.BLEEDING, reduceBleeding, 0);
                    if (bleedingTimer.tick(20) && bleeding.getAmplifier() > 0) {
                        StatusEffectUtil.reduceEffect(performer, ModStatusEffects.BLEEDING, 0, 1);
                    }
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
