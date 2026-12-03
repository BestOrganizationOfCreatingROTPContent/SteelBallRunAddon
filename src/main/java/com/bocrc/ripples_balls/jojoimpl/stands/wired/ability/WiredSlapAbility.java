package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class WiredSlapAbility extends WiredAbility {
    public WiredSlapAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        WiredPortalEffect portal = WiredUtil.getPortal(user);
        if (portal != null && portal.getHook(slot) != null) {
            portal.getHook(slot).release();
            return;
        }

        WiredHookEntity hook = WiredUtil.getMouthHook(user, slot);
        if (hook == null) {
            hook = new WiredHookEntity(user, level);
            hook.setSlot(slot);
            hook.setPos(WiredHookEntity.getMouthOrigin(user));
            level.addFreshEntity(hook);
        } else if (hook.slapTicks > 0) {
            return;
        }

        hook.startSlap(slot == 0);
        level.playSound(null, user.blockPosition(), AddonSoundEvents.WIRED_SHOT.get(), user.getSoundSource(), 1, 0.9F + user.getRandom().nextFloat() * 0.2F);
    }
}
