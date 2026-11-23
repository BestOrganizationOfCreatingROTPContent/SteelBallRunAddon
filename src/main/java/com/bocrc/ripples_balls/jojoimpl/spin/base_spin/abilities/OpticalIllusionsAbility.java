package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class OpticalIllusionsAbility extends SpinActionAbility {
    public OpticalIllusionsAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Illusions::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 4);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 8);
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

