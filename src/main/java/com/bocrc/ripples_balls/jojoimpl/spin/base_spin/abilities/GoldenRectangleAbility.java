package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

// TODO mastery system that removes the example requirement

public class GoldenRectangleAbility extends SpinActionAbility {
    public GoldenRectangleAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, GoldenRectangleAbility.GoldenRectangle::new);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }



    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        if (LivingComponentAction.getAim(power.getUser()) == null || LivingComponentAction.getAim(power.getUser()).getTarget() == null) return ConditionCheck.NEGATIVE;
        ActionTarget aimTarget = LivingComponentAction.getAim(power.getUser()).getTarget();
        if ((!SpinUtil.isBlockGoldenRatioExample(power.getUser().level(), aimTarget.getBlockPos())
        && !SpinUtil.isEntityGoldenRatioExample(aimTarget.getEntity()))
        || aimTarget.getType() == ActionTarget.TargetType.EMPTY) return ConditionCheck.createNegative(Component.translatable(RipplesAddon.MOD_ID + ".warnings.no_golden_ratio_reference"));
        return super.checkSpecificConditions(power);
    }

    public static class GoldenRectangle extends EntityActionInstance {
        public GoldenRectangle(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {

            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (mainHandItem.getItem() instanceof SteelBallItem){
                ItemSpinCharge spinCharge = mainHandItem.get(AddonItemComponents.SPIN_CHARGE.get());
                if (spinCharge != null) {
                    spinCharge = spinCharge.copy();
                    spinCharge.setGoldenRectangle(true);
                    mainHandItem.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
                }
            }
            else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemSpinCharge spinCharge = offHandItem.get(AddonItemComponents.SPIN_CHARGE.get());
                if (spinCharge != null) {
                    spinCharge = spinCharge.copy();
                    spinCharge.setGoldenRectangle(true);
                    offHandItem.set(AddonItemComponents.SPIN_CHARGE.get(), spinCharge);
                }
            }

            if (!level().isClientSide() && performer.isPassenger() && performer.hasEffect(ModStatusEffects.RESOLVE)
                    && ActDataStandEffect.get(StandPower.get(performer)) != null && !ActDataStandEffect.get(StandPower.get(performer)).infiniteRotationCharge) {
                ActDataStandEffect.get(StandPower.get(performer)).infiniteRotationCharge = true;
                ActDataStandEffect.get(StandPower.get(performer)).resync();
            }
        }
    }
}
