package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WiredHookAbility extends WiredAbility {
    public WiredHookAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        LivingEntity user = context.power.getUser();
        if (user != null && WiredUtil.getSlotHook(user, slot) != null) {
            return ConditionCheck.POSITIVE;
        }
        return super.checkConditions(context);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        if (WiredUtil.hasPotHook(user, slot) && WiredUtil.getWaterAimOffset(user) == null) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.hook_busy"));
        }
        return ConditionCheck.POSITIVE;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        WiredHookEntity hook = WiredUtil.getMouthHook(user, slot);
        WiredPortalEffect portal = WiredUtil.getPortal(user);
        Vec3 aimOffset = portal != null? WiredUtil.getWaterAimOffset(user): null;
        if (portal != null && aimOffset != null) {
            if (hook != null) hook.discard();
            portal.sendHook(aimOffset, slot);
            return;
        }
        if (portal != null && portal.getHook(slot) != null) return;

        Vec3 lookVec = user.getLookAngle();
        Vec3 spawnPos = WiredHookEntity.getMouthOrigin(user).add(lookVec.scale(0.35));
        if (hook == null) {
            hook = new WiredHookEntity(user, level);
            hook.setSlot(slot);
            hook.throwHook(spawnPos, lookVec);
            level.addFreshEntity(hook);
        } else {
            ActionTarget aimed = HitResultUtil.clip(user.getEyePosition(), lookVec, 32, 32, level, e -> WiredHookEntity.canHookEntity(e, user),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user, user.getAttributeValue(ModEntityAttributes.STAND_PRECISION));
            hook.aimAt(aimed.getClipPos().orElse(user.getEyePosition().add(lookVec.scale(32))), aimed.getEntity());
        }
        level.playSound(null, user.blockPosition(), AddonSoundEvents.WIRED_SHOT.get(), user.getSoundSource(), 1, 0.9F + user.getRandom().nextFloat() * 0.2F);
    }
}
