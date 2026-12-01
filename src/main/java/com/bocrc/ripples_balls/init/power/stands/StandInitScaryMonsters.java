package com.bocrc.ripples_balls.init.power.stands;

import static com.github.standobyte.jojo.init.power.ModStands.SWITCH_SPECIAL;
import static com.github.standobyte.jojo.init.power.ModStands.USE_SPECIAL;

import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import org.jetbrains.annotations.ApiStatus;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersMakeMinionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersRevertMinionAbility;
import com.bocrc.ripples_balls.powersystem.standpower.type.ScaryMonstersPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;

import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

public class StandInitScaryMonsters {
	public static final String SKIN_VIEW_TYPE = RipplesAddon.MOD_ID + ":scary_monsters";

	@ApiStatus.Internal
	public static ScaryMonstersPowerType create(ResourceLocation id) {
		return Util.make(new ScaryMonstersPowerType(
				new StandStats.Builder()
				.power(12)
				.speed(12)
				.range(2, 5)
				.durability(14)
				.precision(8)
				.build(),

				new MovesetBuilder()
						// hybrid
						.addAbility("sm_claw_slash", AddonStandAbilities.SM_CLAW_SLASH)
						.addAbility("sm_claw_barrage", AddonStandAbilities.SM_CLAW_BARRAGE)


						// full form
						.addAbility("sm_punch", AddonStandAbilities.SM_PUNCH)
						.addAbility("sm_barrage", AddonStandAbilities.SM_BARRAGE)
						.addAbility("sm_bite", AddonStandAbilities.SM_BITE)
						.addAbility("sm_claw_strike", AddonStandAbilities.SM_CLAW_STRIKE)
						.addAbility("sm_tail_swipe", AddonStandAbilities.SM_TAIL_SWIPE)
						.addAbility("sm_carry", AddonStandAbilities.SM_CARRY)

						.addAbility("sm_make_minion", AddonStandAbilities.SM_MAKE_MINION)
//						.addAbility("sm_make_item_minion", AddonStandAbilities.SM_MAKE_ITEM_MINION)
						.addAbility("sm_revert_minion", AddonStandAbilities.SM_REVERT_MINION)
						.addAbility("sm_make_minion_full", AddonStandAbilities.SM_MAKE_MINION, ScaryMonstersMakeMinionAbility::initFullForm)
						.addAbility("sm_revert_minion_full", AddonStandAbilities.SM_REVERT_MINION, ScaryMonstersRevertMinionAbility::initFullForm)

						.makeControlScheme("hotbar")
							.bind("sm_claw_slash", InputMethod.CLICK, InputKey.LMB)
							.bind("sm_claw_barrage", InputMethod.HOLD, InputKey.LMB)

							.bind("sm_punch", InputMethod.CLICK, InputKey.LMB)
							.bind("sm_barrage", InputMethod.HOLD, InputKey.LMB)
							.bind("sm_bite", InputMethod.CLICK, InputKey.LMB.withModifier(InputKey.Modifier.CONTROL))
							.bind("sm_claw_strike", InputMethod.CLICK, InputKey.RMB)
							.bind("sm_tail_swipe", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
//							.bind("sm_make_item_minion", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))

							.makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
							.addToHotbar("sm_make_minion", 0, InputMethod.CLICK)
							.addToHotbar("sm_revert_minion", 0, InputMethod.CLICK)

                            // full form
                            .makeHotbar(1, USE_SPECIAL, SWITCH_SPECIAL)
                            .addToHotbar("sm_carry", 1, InputMethod.CLICK)
                            .addToHotbar("sm_make_minion_full", 1, InputMethod.CLICK)
                            .addToHotbar("sm_revert_minion_full", 1, InputMethod.CLICK)
						.finalizeControlScheme()

						.addSkill(new StandUnlockableSkill("dinosaur_form").setIsStartingSkill().withAbility("sm_claw_slash", "sm_claw_barrage"))
						.addSkill(new StandUnlockableSkill("full_form").setExpToUnlock(150).withAbility("sm_punch", "sm_barrage", "sm_bite", "sm_claw_strike", "sm_tail_swipe").prerequisiteSkill("dinosaur_form"))
						.addSkill(StandUnlockableSkill.unlockableAbility("sm_carry", 50).prerequisiteSkill("full_form"))

				, id)
			.discTooltipWIP(true),
			stand -> {
				stand.makeSummonedStandObj = ScaryMonstersStandSummon::new;
				stand.skinUIType = SKIN_VIEW_TYPE;
				stand.discStoryPartPriority = 28;
			});
	}
}
