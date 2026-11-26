package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.WiredPotView;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WiredNextBaitAbility extends WiredAbility {
    public WiredNextBaitAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        BlockPos potPos = WiredUtil.getActivePotPos(user);
        if (potPos == null) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_pot"));
        }
        if (user.distanceToSqr(Vec3.atCenterOf(potPos)) > 16 * 16) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.pot_too_far"));
        }

        WiredPortalEffect portal = WiredUtil.getPortal(user);
        boolean holding = user.level().isClientSide()? WiredPotView.hasHookedEntity(): portal != null && portal.hasHookedEntity();
        if (holding) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.hook_holding"));
        }
        return ConditionCheck.POSITIVE;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;
        WiredPortalEffect portal = WiredUtil.getPortal(user);
        if (portal != null) portal.nextExit();
    }
}
