package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ScaryMonstersTailSwipeAbility extends EntityActionAbility {
	public ScaryMonstersTailSwipeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, TailSwipe::new);
		setDefaultPhaseLength(ActionPhase.WINDUP, 8);
		setDefaultPhaseLength(ActionPhase.PERFORM, 1);
		setDefaultPhaseLength(ActionPhase.RECOVERY, 11);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersPlaceholderAbility.isInForm(context, true);
	}

	public static class TailSwipe extends EntityActionInstance {
		public TailSwipe(EntityActionType ability) {
			super(ability);
		}

		@Override
		public void actionPerformStart() {
			if (level().isClientSide()) return;
			ScaryMonstersMinion minion = performer instanceof ScaryMonstersMinion __ ? __ : null;
			double radius = minion != null ? 1.5 * minion.getScale() : 2.5;
			float damage = minion != null ? (float) minion.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7F : 6;
			float knockback = minion != null ? 1.2F * (1 - minion.getBites() * 0.25F) : 1.5F;
			for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, performer.getBoundingBox().inflate(radius),
					e -> e != performer && e.isAlive() && !performer.isAlliedTo(e) && !performer.hasPassenger(e) && e != performer.getVehicle())) {
				if (ScaryMonstersPunchAbility.hurt(performer, living, damage)) {
					living.knockback(knockback, performer.getX() - living.getX(), performer.getZ() - living.getZ());
					living.hurtMarked = true;
				}
			}
		}
	}
}
