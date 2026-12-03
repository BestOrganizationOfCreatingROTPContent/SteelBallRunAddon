package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer.BufferingState;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RedirectingThrowAbility extends SpinActionAbility {
    public RedirectingThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, RedirectingThrowAbility.RedirectingThrow::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP,5);
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }

    @Override
    protected boolean requireSteelBall(){
        return true;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, BufferingState.clickOnly());
    }

    public static class RedirectingThrow extends BallThrowAbility.BallThrow {
        public RedirectingThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public SteelBallProjectile getProjectile(ItemStack ballStack){
            return new SteelBallProjectile(performer, level(), ballStack, SteelBallProjectile.BallThrow.REDIRECTING_THROW);
        }
    }
}
