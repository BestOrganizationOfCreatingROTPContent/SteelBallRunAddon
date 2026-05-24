package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombOnItemAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.*;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;

public final class AddonStandAbilities {
	public static void load() {}

    // CREAM STARTER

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

    // BOKU NO RHYTHM WO KIITEKURE

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombAbility>> BNRWK_BOMB = ABILITY_TYPES.register(
            "bnrwk_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombOnItemAbility>> BNRWK_ITEM_BOMB = ABILITY_TYPES.register(
            "bnrwk_item_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombOnItemAbility::new));


	public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> _PLACEHOLDER = ABILITY_TYPES.register(
			"test_placeholder", key -> new AbilityType<>(key, Ability::new));
}