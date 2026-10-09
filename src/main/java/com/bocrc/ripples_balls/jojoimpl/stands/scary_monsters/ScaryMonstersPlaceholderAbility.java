package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.JojoModUtil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ScaryMonstersPlaceholderAbility extends Ability {
	public boolean fullForm;

	public ScaryMonstersPlaceholderAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean fullForm) {
		super(abilityType, abilityId);
		this.fullForm = fullForm;
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		StandPower standPower = PowerClass.STAND.cast(context);
		return super.isAbilityAvailable(context) && standPower != null
				&& standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand
				&& stand.isFullForm() == fullForm;
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (!level.isClientSide()) {
			JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.wip", Component.translatable(nameTlKey)));
		}
	}
}
