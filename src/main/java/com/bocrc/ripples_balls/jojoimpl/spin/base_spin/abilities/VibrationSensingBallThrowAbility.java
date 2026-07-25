package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class VibrationSensingBallThrowAbility extends SpinActionAbility {
    public VibrationSensingBallThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, VibrationSensingBallThrowAbility.VibrationSensingBallThrow::new);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    public static class VibrationSensingBallThrow extends BallThrowAbility.BallThrow {
        public VibrationSensingBallThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public SteelBallProjectile getProjectile(ItemStack ballStack) {
            return new SteelBallProjectile(performer, level(), ballStack, SteelBallProjectile.BallThrow.VIBRATION_SENSING_THROW);
        }
    }
}
