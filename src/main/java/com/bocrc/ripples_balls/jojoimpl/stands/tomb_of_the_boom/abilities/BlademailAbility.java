package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.BlademailEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.world.entity.Entity;

public class BlademailAbility extends StandEntityAbility {
    public BlademailAbility(AbilityType<?> abilityType, AbilityId abilityId) { super(abilityType, abilityId, Blademail::new); }

    public static class Blademail extends EntityActionInstance {
        public Blademail(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                StandEntity stand = performer instanceof StandEntity s ? s : null;
                if (stand == null) return;
                StandPower power = stand.getUserPower();
                if (power == null) return;

                var effect = power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_BLADEMAIL.get(), power.getUser());
                if (effect.isPresent()) {
                    effect.get().remove();
                } else castAbilityOn(power, power.getUser());
            }
        }

        private static void castAbilityOn(StandPower power, Entity target) {
            float damage = BlademailEffect.CONTACT_DAMAGE;
            if (target == power.getUser()) damage *= 2;
            target.hurt(target.level().damageSources().thorns(target), damage);

            addEffect(power, target);
        }

        private static void addEffect(StandPower power, Entity target) {
            var effect = AddonStandEffects.EFFECT_BLADEMAIL.get().create(target.level());
            effect.withTarget(target);
            effect.withStand(power);
            power.userStandEffects.addEffect(effect);
        }
    }
}
