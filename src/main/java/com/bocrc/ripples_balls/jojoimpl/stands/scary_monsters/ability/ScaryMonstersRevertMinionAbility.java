package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ScaryMonstersRevertMinionAbility extends Ability {
	public boolean fullForm;

	public ScaryMonstersRevertMinionAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId);
	}

	public void initFullForm() {
		fullForm = true;
		spriteName = abilityId.nameInMoveset().replace("_full", "");
		nameTlKey = tlKey(spriteName);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersStandSummon.isInFullForm(context.getUser()) == fullForm;
	}

	@Override
	public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
		ActionTarget target = isClientPlayer ? ClientsideAim.playerAim.getTarget() : ActionTarget.EMPTY;
		serverboundBuf.writeInt(target.getType() == ActionTarget.TargetType.ENTITY && target.getEntity() != null ? target.getEntity().getId() : -1);
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (level.isClientSide() || extraClientInput.readableBytes() < 4) return;
		if (level.getEntity(extraClientInput.readInt()) instanceof ScaryMonstersMinion minion && minion.isOwnedBy(user)) {
			minion.revert();
			return;
		}

		for (ScaryMonstersMinion minion : level.getEntitiesOfClass(ScaryMonstersMinion.class, user.getBoundingBox().inflate(32), m -> m.isOwnedBy(user))) {
			minion.revert();
		}
	}
}
