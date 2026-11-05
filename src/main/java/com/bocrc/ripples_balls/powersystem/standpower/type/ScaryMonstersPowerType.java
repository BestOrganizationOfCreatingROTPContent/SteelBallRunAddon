package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandAwakening.AwakeningStage;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.util.functions.JojoModUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class ScaryMonstersPowerType extends StandType {
	public ScaryMonstersPowerType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
		super(stats, moveset, id);
	}

	@Override
	public void onUserSummonCommand(LivingEntity user, StandPower standPower) {
		if (user.level().isClientSide()) return;

		boolean canUseFullForm = standPower.getCurTypeData() != null && standPower.getCurTypeData().isSkillUnlocked("full_form");
		if (standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
			if (stand.isFullForm()) {
				stand.setFullForm(false);
			}
			else if (canUseFullForm) {
				stand.setFullForm(true);
			}
			else {
				JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.scary_monsters.no_full_form"));
			}
		}
		else if (!canUseFullForm) {
			JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.scary_monsters.no_full_form"));
		}
		else if (onTrySummon(user, standPower) && summon(user, standPower)
				&& standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
			stand.setFullForm(true);
		}
	}

	public void onMenuToggled(LivingEntity user, StandPower standPower, boolean menuOpen, boolean closeFullForm) {
		if (menuOpen) {
			if (standPower.userStandAwakeningState.stage != AwakeningStage.FULL_CONTROL) return;
			playSummonSound = false;
			summon(user, standPower);
			playSummonSound = true; // oh...
		}
		else if (standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && (closeFullForm || !stand.isFullForm())) {
			forceUnsummon(user, standPower);
		}
	}

	@Override
	public void forceUnsummon(LivingEntity user, StandPower standPower) {
		if (standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
			stand.setFullForm(false);
		}
		super.forceUnsummon(user, standPower);
		if (user != null) user.refreshDimensions();
	}

	@Override
	public void addAddonCredits() {
		if (createdIn == StandCreationSource.REGISTRY){
			discExtraTooltip.add(
					Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
							.withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
			discExtraTooltip.add(
					Component.translatable("item.jojo_ripples.stand_disc.stand_author", "Weever, StandoByte")
							.withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
		}
	}
}
