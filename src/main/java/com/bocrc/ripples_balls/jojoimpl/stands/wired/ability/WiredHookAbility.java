package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import java.util.List;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WiredHookAbility extends WiredAbility {
    public WiredHookAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        LivingEntity user = context.power.getUser();
        if (user != null && getHooks(user).size() >= maxHooks) return ConditionCheck.POSITIVE;
        return super.checkConditions(context);
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        List<WiredHookEntity> hooks = getHooks(user);
        if (hooks.size() >= maxHooks) {
            hooks.forEach(Entity::discard);
            level.playSound(null, user.blockPosition(), SoundEvents.CHAIN_BREAK, user.getSoundSource(), 0.5F, 1.2F);
            return;
        }

        Vec3 look = user.getLookAngle();
        WiredHookEntity hook = new WiredHookEntity(user, level);
        hook.fire(user.getEyePosition().add(look.scale(0.35)), look, 2.4F);
        for (WiredHookEntity other : hooks) {
            if (other.target != null) hook.avoidId = other.target.getId();
        }
        level.addFreshEntity(hook);

        level.playSound(null, user.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, user.getSoundSource(), 0.6F, 1.1F);
    }
}
