package com.bocrc.ripples_balls.init.power;

import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;

import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSCoordinateAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectGrid;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.*;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;

import net.neoforged.neoforge.registries.DeferredHolder;

public final class AddonStandAbilities {
	public static void load() {}

	public static final DeferredHolder<AbilityType<?>, AbilityType<CreamStarterShotAbility>> CS_SHOT = ABILITY_TYPES.register(
			"cs_shot", key -> new AbilityType<>(key, CreamStarterShotAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<AutoHealAbility>> AUTO_HEAL = ABILITY_TYPES.register(
			"cs_auto_heal", key -> new AbilityType<>(key, AutoHealAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ChangeModeAbility>> CHANGE_MODE = ABILITY_TYPES.register(
			"cs_change_mode", key -> new AbilityType<>(key, ChangeModeAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<FillAbility>> FILL = ABILITY_TYPES.register(
			"cs_fill", key -> new AbilityType<>(key, FillAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<PutPotionInside>> PUT_POTION = ABILITY_TYPES.register(
			"put_potion", key -> new AbilityType<>(key, PutPotionInside::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<FillEntitiesAction>> FILL_ENTITY = ABILITY_TYPES.register(
			"cs_fill_entity", key -> new AbilityType<>(key, FillEntitiesAction::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<SelfDeformAction>> CS_SELF_DEFORM = ABILITY_TYPES.register(
			"cs_selfdeform", key -> new AbilityType<>(key, SelfDeformAction::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<DeformTargetAbility>> CS_DEFORM = ABILITY_TYPES.register(
			"cs_deform", key -> new AbilityType<>(key, DeformTargetAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<PutItemAction>> CS_PUT_ITEM = ABILITY_TYPES.register(
			"cs_put_item", key -> new AbilityType<>(key, PutItemAction::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<GiveMeatMaskAction>> MEAT_MASK = ABILITY_TYPES.register(
			"cs_meat_mask", key -> new AbilityType<>(key, GiveMeatMaskAction::new));

	// chocolate disco
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSSelectGrid>> CS_SELECT_GRID = ABILITY_TYPES.register("cs_select_grid", key -> new AbilityType<>(key, CSSelectGrid::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_A = ABILITY_TYPES.register("cs_letter_a", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 0)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_B = ABILITY_TYPES.register("cs_letter_b", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 1)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_C = ABILITY_TYPES.register("cs_letter_c", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 2)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_D = ABILITY_TYPES.register("cs_letter_d", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 3)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_E = ABILITY_TYPES.register("cs_letter_e", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 4)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_F = ABILITY_TYPES.register("cs_letter_f", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_G = ABILITY_TYPES.register("cs_letter_g", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 6)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_H = ABILITY_TYPES.register("cs_letter_h", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 7)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_I = ABILITY_TYPES.register("cs_letter_i", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 8)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_J = ABILITY_TYPES.register("cs_letter_j", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 9)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_LETTER_K = ABILITY_TYPES.register("cs_letter_k", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, true, 10)));

	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_1 = ABILITY_TYPES.register("cs_number_1", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 0)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_2 = ABILITY_TYPES.register("cs_number_2", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 1)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_3 = ABILITY_TYPES.register("cs_number_3", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 2)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_4 = ABILITY_TYPES.register("cs_number_4", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 3)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_5 = ABILITY_TYPES.register("cs_number_5", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 4)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_6 = ABILITY_TYPES.register("cs_number_6", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_7 = ABILITY_TYPES.register("cs_number_7", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 6)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_8 = ABILITY_TYPES.register("cs_number_8", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 7)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_9 = ABILITY_TYPES.register("cs_number_9", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 8)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_10 = ABILITY_TYPES.register("cs_number_10", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 9)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSCoordinateAbility>> CS_NUMBER_11 = ABILITY_TYPES.register("cs_number_11", key -> new AbilityType<>(key, (t, id) -> new CSCoordinateAbility(t, id, false, 10)));


	public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> _PLACEHOLDER = ABILITY_TYPES.register(
			"test_placeholder", key -> new AbilityType<>(key, Ability::new));
}