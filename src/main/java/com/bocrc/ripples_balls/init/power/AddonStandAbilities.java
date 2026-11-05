package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.jojoimpl.body_parts.ZipUnzipAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombOnItemAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceParticleBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.*;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectGrid;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.CivilWarGetGuiltAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.*;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities.TimeRewindAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredAmbushAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredHookAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ActSelectAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ShootNailAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.*;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyDefensivePoseAction;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.test.GiveSpinAbility;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredSendAwayAbility;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;
import static com.github.standobyte.jojo.init.power.ModStandAbilities.STAND_EFFECT_TYPES;

public final class AddonStandAbilities {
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
			"totb_magnify_particles", key -> new AbilityType<>(key, MagnifyParticlesAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CancelMagnifyParticlesAbility>> CANCEL_MAGNIFY_PARTICLES = ABILITY_TYPES.register(
			"totb_cancel_magnify_particles", key -> new AbilityType<>(key, CancelMagnifyParticlesAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<EntityMagnetsAbility>> ENTITY_MAGNETS = ABILITY_TYPES.register(
			"totb_entity_magnets", key -> new AbilityType<>(key, EntityMagnetsAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CancelEntityMagnetsAbility>> CANCEL_ENTITY_MAGNETS = ABILITY_TYPES.register(
			"totb_cancel_entity_magnets", key -> new AbilityType<>(key, CancelEntityMagnetsAbility::new));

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

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceParticleBombAbility>> BNRWK_PARTICLE_BOMB = ABILITY_TYPES.register(
            "bnrwk_particle_bomb", key -> new AbilityType<>(key, BNRWKPlaceParticleBombAbility::new));

	// <================================== CTR ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<CatchTheBladeAbility>> RAIN_BLADE = ABILITY_TYPES.register(
			"ctr_rain_blade", key -> new AbilityType<>(key, CatchTheBladeAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CatchThePunchAbility>> RAIN_PUNCH = ABILITY_TYPES.register(
			"ctr_rain_punch", key -> new AbilityType<>(key, CatchThePunchAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<RainWalkAbility>> RAIN_WALK = ABILITY_TYPES.register(
			"ctr_rain_walk", key -> new AbilityType<>(key, RainWalkAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CatchTheTeleportAbility>> RAIN_TP = ABILITY_TYPES.register(
			"ctr_teleport", key -> new AbilityType<>(key, CatchTheTeleportAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CatchTheHealthAbility>> RAIN_OVER_HEAL = ABILITY_TYPES.register(
			"ctr_over", key -> new AbilityType<>(key, CatchTheHealthAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CatchTheProjectilesAbility>> RAIN_SHIELD = ABILITY_TYPES.register(
			"ctr_shielding", key -> new AbilityType<>(key, CatchTheProjectilesAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<RainJailAbility>> RAIN_JAIL = ABILITY_TYPES.register(
			"ctr_jail", key -> new AbilityType<>(key, RainJailAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<UnJailTheAbility>> RAIN_UNJAIL = ABILITY_TYPES.register(
			"ctr_unjail", key -> new AbilityType<>(key, UnJailTheAbility::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<RainWalkingEffect>> RAIN_WALKING = STAND_EFFECT_TYPES.register(
			"ctr_rain_walking", key -> new EntityCustomEffectType<>(key, RainWalkingEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<RainShieldEffect>> RAIN_SHIELDING = STAND_EFFECT_TYPES.register(
			"ctr_rain_shield", key -> new EntityCustomEffectType<>(key, RainShieldEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<RainHealthEffect>> RAIN_OVER_HEALING = STAND_EFFECT_TYPES.register(
			"ctr_rain_health", key -> new EntityCustomEffectType<>(key, RainHealthEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<RainJailEffect>> RAIN_JAILING = STAND_EFFECT_TYPES.register(
			"ctr_rain_jail", key -> new EntityCustomEffectType<>(key, RainJailEffect::new));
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

	// <================================== Civil War ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<CivilWarGetGuiltAbility>> CIVIL_WAR_GET_GUILT = ABILITY_TYPES.register(
			"civil_war_get_guilt", key -> new AbilityType<>(key, CivilWarGetGuiltAbility::new));

    // <================================== Other ==================================>

    public static final DeferredHolder<AbilityType<?>, AbilityType<GiveSpinAbility>> _PLACEHOLDER = ABILITY_TYPES.register(
			"test_placeholder", key -> new AbilityType<>(key, GiveSpinAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ZipUnzipAbility>> TEST_ZIP_UNZIP = ABILITY_TYPES.register(
			"test_zip_unzip", key -> new AbilityType<>(key, ZipUnzipAbility::new));
}