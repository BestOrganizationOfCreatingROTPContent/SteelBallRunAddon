package com.bocrc.ripples_balls.init.power.stands;

import static com.github.standobyte.jojo.init.power.ModStands.SWITCH_SPECIAL;
import static com.github.standobyte.jojo.init.power.ModStands.USE_SPECIAL;

import org.jetbrains.annotations.ApiStatus;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;

import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

public class StandInitScaryMonsters {
	public static final String SKIN_VIEW_TYPE = RipplesAddon.MOD_ID + ":scary_monsters";

	@ApiStatus.Internal
	public static StandType create(ResourceLocation id) {
		return Util.make(new StandType(
				new StandStats.Builder()
				.power(12)
				.speed(12)
				.range(2, 5)
				.durability(14)
				.precision(8)
				.build(),

				new MovesetBuilder()


//				.makeControlScheme("hotbar")
//					.makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
//				.finalizeControlScheme()


				.addSkill(new StandUnlockableSkill("dinosaur_form").setIsStartingSkill())

				, id)
			.discTooltipExperimental(), 
			stand -> {
				stand.makeSummonedStandObj = ScaryMonstersStandSummon::new;
				stand.skinUIType = SKIN_VIEW_TYPE;
			});
	}
}
