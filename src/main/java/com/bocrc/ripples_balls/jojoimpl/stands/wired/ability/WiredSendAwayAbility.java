package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class WiredSendAwayAbility extends WiredAbility {
    public WiredSendAwayAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    private static LivingEntity findTarget(LivingEntity user, List<WiredHookEntity> hooks) {
        IntSet hookedIds = new IntOpenHashSet();
        hooks.stream().filter(hook -> hook.hookedEntity != null).forEach(hook -> hookedIds.add(hook.hookedEntity.getId()));
        ActionTarget hit = HitResultUtil.clip(user.getEyePosition(), user.getLookAngle(), 12, 12, user.level(),
                e -> WiredHookEntity.canHookEntity(e, user) && e.isPickable() && !hookedIds.contains(e.getId()),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user, user.getAttributeValue(ModEntityAttributes.STAND_PRECISION));
        return hit.getEntity() instanceof LivingEntity living? living: null;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        BlockPos potPos = WiredUtil.getActivePotPos(user);
        if (potPos == null) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_pot"));
        }
        if (user.distanceToSqr(Vec3.atCenterOf(potPos)) > 8 * 8) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.pot_too_far"));
        }

        List<WiredHookEntity> hooks = WiredUtil.getUserHooks(user);
        if (hooks.stream().anyMatch(hook -> hook.getSlot() == slot) || WiredUtil.hasPotHook(user, slot)) {
            return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.hooks_busy"));
        }

        return findTarget(user, hooks) == null? ConditionCheck.NEGATIVE: ConditionCheck.POSITIVE;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        WiredPortalEffect portal = WiredUtil.getPortal(user);
        if (portal == null || portal.getHook(slot) != null) return;

        List<WiredHookEntity> hooks = WiredUtil.getUserHooks(user);
        if (hooks.stream().anyMatch(hook -> hook.getSlot() == slot)) return;

        LivingEntity target = findTarget(user, hooks);
        if (target == null) return;

        WiredHookEntity hook = new WiredHookEntity(user, level);
        hook.setSlot(slot);
        hook.dragThroughPot(target, WiredUtil.getCauldronWaterCenter(level, portal.pos), portal.exitPos);
        level.addFreshEntity(hook);

        level.playSound(null, portal.pos, SoundEvents.FISHING_BOBBER_THROW, user.getSoundSource(), 0.7f, 0.85f);
        level.playSound(null, BlockPos.containing(portal.exitPos), SoundEvents.FISHING_BOBBER_SPLASH, user.getSoundSource(), 0.8f, 1.0f);
    }
}
