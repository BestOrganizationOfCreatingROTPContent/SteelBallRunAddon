package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus;

// TODO: replace this class with "ScaryMonstersAbility"
public class ScaryMonstersPlaceholderAbility extends Ability {
	public boolean fullForm;

	public ScaryMonstersPlaceholderAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean fullForm) {
		super(abilityType, abilityId);
		this.fullForm = fullForm;
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && isInForm(context, fullForm);
	}


	@Deprecated(forRemoval = true)
	public static boolean isInForm(Power<?> context, boolean fullForm) {
		var user = context.getUser();
		return fullForm ?
				ScaryMonstersStandSummon.isInFullForm(user) :
				ScaryMonstersStandSummon.isInHybridForm(user);
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (!level.isClientSide()) {
			JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.wip", Component.translatable(nameTlKey)));
		}
	}
}
