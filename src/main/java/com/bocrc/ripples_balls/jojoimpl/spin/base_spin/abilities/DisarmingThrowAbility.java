package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class DisarmingThrowAbility extends SpinActionAbility {
    public DisarmingThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DisarmingThrowAbility.DisarmingThrow::new);
    }

    @Override
    protected boolean requireSteelBall(){
        return true;
    }

    public static class DisarmingThrow extends BallThrowAbility.BallThrow {
        public DisarmingThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public SteelBallProjectile getProjectile(ItemStack ballStack){
            return new SteelBallProjectile(performer, level(), ballStack, SteelBallProjectile.BallThrow.DISARMING_THROW);
        }
    }
}
