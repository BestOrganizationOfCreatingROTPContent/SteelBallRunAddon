package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.WiredPotView;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer.BufferingState;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class WiredReelAbility extends WiredAbility {
    public WiredReelAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        if (WiredUtil.getMouthHook(user, slot) != null || WiredUtil.hasPotHook(user, slot)) {
            return ConditionCheck.POSITIVE;
        }
        return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_hooks"));
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput,
            InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        bufferingState.isActionSuccess = true;
        if (level.isClientSide()) {
            WiredPotView.heldReelSlot = slot;
            return __ -> {
                if (WiredPotView.heldReelSlot == slot) WiredPotView.heldReelSlot = -1;
            };
        }

        level.playSound(null, user.blockPosition(), SoundEvents.CHAIN_PLACE, user.getSoundSource(), 0.6f, 0.7f);
        return __ -> {};
    }
}
