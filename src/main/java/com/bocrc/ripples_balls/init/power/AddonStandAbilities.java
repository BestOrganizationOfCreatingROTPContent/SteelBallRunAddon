package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombOnItemAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectGrid;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.*;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities.TimeRewindAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredAmbushAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredHookAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersCarryAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersMakeItemMinionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersMakeMinionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersRevertMinionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersFullSelfTransformEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersPlaceholderAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersPunchAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ActSelectAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ShootNailAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.MagnifyParticlesAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyDefensivePoseAction;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.test.GiveSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredSendAwayAbility;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;

public final class AddonStandAbilities {
	public static final DeferredRegister<EntityCustomEffectType<?>> STAND_EFFECTS = DeferredRegister.create(JojoRegistries.STAND_EFFECTS_REG, RipplesAddon.MOD_ID);

	public static void load() {}

	// <================================== Cream Starter ==================================>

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

	// <================================== Mandom ==================================>

	public static final DeferredHolder<AbilityType<?>, AbilityType<TimeRewindAbility>> REWIND = ABILITY_TYPES.register(
			"time_rewind", key -> new AbilityType<>(key, TimeRewindAbility::new));

	// <================================== Tomb of the Boom ==================================>

	public static final DeferredHolder<AbilityType<?>, AbilityType<MagnifyParticlesAbility>> MAGNIFY_PARTICLES = ABILITY_TYPES.register(
			"tomb_of_the_boom_magnify_particles", key -> new AbilityType<>(key, MagnifyParticlesAbility::new));

    // <================================== Chocolate Disco ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSSelectGrid>> CS_SELECT_GRID = ABILITY_TYPES.register("cs_select_grid", key -> new AbilityType<>(key, CSSelectGrid::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSSelectEntity>> CS_SELECT_ENTITY = ABILITY_TYPES.register("cs_select_entity", key -> new AbilityType<>(key, CSSelectEntity::new));

    // <================================== Tusk ==================================>

    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_1 = ABILITY_TYPES.register(
            "select_act_1", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 0)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_2 = ABILITY_TYPES.register(
            "select_act_2", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 1)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_3 = ABILITY_TYPES.register(
            "select_act_3", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 2)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_4 = ABILITY_TYPES.register(
            "select_act_4", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 3)));

    public static final DeferredHolder<AbilityType<?>, AbilityType<ShootNailAbility>> SHOOT_NAIL = ABILITY_TYPES.register(
            "shoot_nail", key -> new AbilityType<>(key, ShootNailAbility::new));

    // <================================== Boku No Rhythm Wo Kiitekure ==================================>
    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombAbility>> BNRWK_BOMB = ABILITY_TYPES.register(
            "bnrwk_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombOnItemAbility>> BNRWK_ITEM_BOMB = ABILITY_TYPES.register(
            "bnrwk_item_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombOnItemAbility::new));

    // <================================== 20th Century Boy ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<TwentyCenturyBoyDefensivePoseAction>> TWENTIETH_CB_DEFENSE = ABILITY_TYPES.register(
			"20thcb_defense", key -> new AbilityType<>(key, TwentyCenturyBoyDefensivePoseAction::new));
    // <================================== Wired ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredHookAbility>> WIRED_HOOK = ABILITY_TYPES.register(
			"wired_hook", key -> new AbilityType<>(key, WiredHookAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredAmbushAbility>> WIRED_AMBUSH = ABILITY_TYPES.register(
			"wired_ambush", key -> new AbilityType<>(key, WiredAmbushAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredSendAwayAbility>> WIRED_SEND_AWAY = ABILITY_TYPES.register(
			"wired_send_away", key -> new AbilityType<>(key, WiredSendAwayAbility::new));


    // <================================== Scary Monsters ==================================>

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<ScaryMonstersFullSelfTransformEffect>> EFFECT_SM_SELF_FULL_TRANSFORM = STAND_EFFECTS.register(
			"sm_self_full_transform", key -> new EntityCustomEffectType<>(key, ScaryMonstersFullSelfTransformEffect::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersPlaceholderAbility>> SM_PARTIAL_PLACEHOLDER = ABILITY_TYPES.register(
			"sm_partial_placeholder", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPlaceholderAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPlaceholderAbility(abilityType, abilityId, false)));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersPlaceholderAbility>> SM_FULL_PLACEHOLDER = ABILITY_TYPES.register(
			"sm_full_placeholder", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPlaceholderAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPlaceholderAbility(abilityType, abilityId, true)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersCarryAbility>> SM_CARRY = ABILITY_TYPES.register(
			"sm_carry", key -> new AbilityType<>(key, ScaryMonstersCarryAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersPunchAbility>> SM_CLAW_SLASH = ABILITY_TYPES.register(
			"sm_claw_slash", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPunchAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPunchAbility(abilityType, abilityId, false, 5, 3.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersBarrageAbility>> SM_CLAW_BARRAGE = ABILITY_TYPES.register(
			"sm_claw_barrage", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersBarrageAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersBarrageAbility(abilityType, abilityId, false, 1.5F, 3.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersPunchAbility>> SM_PUNCH = ABILITY_TYPES.register(
			"sm_punch", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPunchAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPunchAbility(abilityType, abilityId, true, 8, 4.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersBarrageAbility>> SM_BARRAGE = ABILITY_TYPES.register(
			"sm_barrage", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersBarrageAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersBarrageAbility(abilityType, abilityId, true, 2.5F, 4.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersMakeMinionAbility>> SM_MAKE_MINION = ABILITY_TYPES.register(
			"sm_make_minion", key -> new AbilityType<>(key, ScaryMonstersMakeMinionAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersMakeItemMinionAbility>> SM_MAKE_ITEM_MINION = ABILITY_TYPES.register(
			"sm_make_item_minion", key -> new AbilityType<>(key, ScaryMonstersMakeItemMinionAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersRevertMinionAbility>> SM_REVERT_MINION = ABILITY_TYPES.register(
			"sm_revert_minion", key -> new AbilityType<>(key, ScaryMonstersRevertMinionAbility::new));


    // <================================== Other ==================================>

    public static final DeferredHolder<AbilityType<?>, AbilityType<GiveSpinAbility>> _PLACEHOLDER = ABILITY_TYPES.register(
			"test_placeholder", key -> new AbilityType<>(key, GiveSpinAbility::new));
}