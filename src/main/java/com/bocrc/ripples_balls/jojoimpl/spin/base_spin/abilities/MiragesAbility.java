package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class MiragesAbility extends SpinActionAbility {
    public MiragesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MiragesAbility.Mirages::new);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    public static class Mirages extends DropShardShootingBallAbility.DropShardShootingBall {
        public Mirages(EntityActionType ability) {
            super(ability);
        }

        @Override
        public SteelBallOnGround getProjectile(ItemStack ballStack) {
            return new SteelBallOnGround(performer, level(), ballStack, SteelBallOnGround.BallEffect.MIRAGES);
        }
    }
}

