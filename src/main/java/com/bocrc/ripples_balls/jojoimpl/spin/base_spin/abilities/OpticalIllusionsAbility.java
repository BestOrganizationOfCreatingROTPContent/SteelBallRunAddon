package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class OpticalIllusionsAbility extends SpinActionAbility {
    public OpticalIllusionsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Illusions::new);
        cooldown = 200;
        setDefaultPhaseLength(ActionPhase.WINDUP, 4);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 8);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        ItemStack ball = user.getMainHandItem().getItem() instanceof SteelBallItem ? user.getMainHandItem() : user.getOffhandItem();
        ItemSpinCharge charge = ball.get(AddonItemComponents.SPIN_CHARGE.get());
        if (charge == null || charge.getSpinCharge() < charge.getMaxSpinCharge() / 2) return ConditionCheck.NEGATIVE;
        return super.checkSpecificConditions(power);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    public static class Illusions extends DropShardShootingBallAbility.DropShardShootingBall {
        public Illusions(EntityActionType ability) {
            super(ability);
        }

        @Override
        public SteelBallOnGround getProjectile(ItemStack ballStack) {
            return new SteelBallOnGround(performer, level(), ballStack, SteelBallOnGround.BallEffect.MIRAGES);
        }
    }
}

