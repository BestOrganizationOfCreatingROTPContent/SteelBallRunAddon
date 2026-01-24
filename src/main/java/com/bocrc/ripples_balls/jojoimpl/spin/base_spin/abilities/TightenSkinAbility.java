package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class TightenSkinAbility extends SpinActionAbility {
    public TightenSkinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, TightenSkinAbility.TightenSkin::new);
    }

    public static class TightenSkin extends EntityActionInstance {
        public TightenSkin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            performer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 4, false, false, false));
        }
    }
}
