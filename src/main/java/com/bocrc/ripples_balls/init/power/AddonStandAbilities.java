package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.ZipUnzipAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombOnInventoryItemAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceBombOnItemAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities.BNRWKPlaceParticleBombAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.*;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability.CSSelectGrid;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.CivilWarGetGuiltAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.*;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities.TimeRewindAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersFullSelfTransformEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.*;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.*;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.*;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.*;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyDefensivePoseAction;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.test.GiveSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredSlapAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredNextBaitAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredReelAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredHookAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.ability.WiredSendAwayAbility;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojoimpl.stands._entitybase.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;
import static com.github.standobyte.jojo.init.power.ModStandAbilities.STAND_EFFECT_TYPES;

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
			"totb_magnify_particles", key -> new AbilityType<>(key, MagnifyParticlesAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CancelMagnifyParticlesAbility>> CANCEL_MAGNIFY_PARTICLES = ABILITY_TYPES.register(
			"totb_cancel_magnify_particles", key -> new AbilityType<>(key, CancelMagnifyParticlesAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<MagnetBindingAbility>> MAGNET_BINDING = ABILITY_TYPES.register(
			"totb_magnet_binding", key -> new AbilityType<>(key, MagnetBindingAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CancelMagnetBindingAbility>> CANCEL_MAGNET_BINDING = ABILITY_TYPES.register(
			"totb_cancel_magnet_binding", key -> new AbilityType<>(key, CancelMagnetBindingAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<EntityMagnetsAbility>> ENTITY_MAGNETS = ABILITY_TYPES.register(
			"totb_entity_magnets", key -> new AbilityType<>(key, EntityMagnetsAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CancelEntityMagnetsAbility>> CANCEL_ENTITY_MAGNETS = ABILITY_TYPES.register(
			"totb_cancel_entity_magnets", key -> new AbilityType<>(key, CancelEntityMagnetsAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<SandProjectilesAbility>> SAND_PROJECTILES = ABILITY_TYPES.register(
			"totb_sand_projectiles", key -> new AbilityType<>(key, SandProjectilesAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<DisguiseAbility>> DISGUISE = ABILITY_TYPES.register(
			"totb_disguise", key -> new AbilityType<>(key, DisguiseAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ChaseEntityAbility>> CHASE_TARGET = ABILITY_TYPES.register(
			"totb_chase_target", key -> new AbilityType<>(key, ChaseEntityAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<BlademailAbility>> BLADEMAIL = ABILITY_TYPES.register(
			"totb_blademail", key -> new AbilityType<>(key, BlademailAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<AbsorbIronAbility>> ABSORB_IRON = ABILITY_TYPES.register(
			"totb_absorb_iron", key -> new AbilityType<>(key, AbsorbIronAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<AbsorbIronFromItemAbility>> ABSORB_IRON_FROM_ITEM = ABILITY_TYPES.register(
			"totb_absorb_iron_from_item", key -> new AbilityType<>(key, AbsorbIronFromItemAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityGuardAbility>> TOTB_GUARD = ABILITY_TYPES.register(
			"totb_guard", key -> new AbilityType<>(key, (AbilityType<StandEntityGuardAbility> abilityType, AbilityId abilityId) -> new StandEntityGuardAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && !(context instanceof StandPower power && GuardDisassembleAbility.isGuardActive(power));
				}
			}));

	public static final DeferredHolder<AbilityType<?>, AbilityType<GuardDisassembleAbility>> GUARD_DISASSEMBLE = ABILITY_TYPES.register(
			"totb_guard_disassemble", key -> new AbilityType<>(key, GuardDisassembleAbility::new));

    // <================================== Chocolate Disco ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSSelectGrid>> CS_SELECT_GRID = ABILITY_TYPES.register("cs_select_grid", key -> new AbilityType<>(key, CSSelectGrid::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<CSSelectEntity>> CS_SELECT_ENTITY = ABILITY_TYPES.register("cs_select_entity", key -> new AbilityType<>(key, CSSelectEntity::new));

    // <================================== Tusk ==================================>

    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_1 = ABILITY_TYPES.register(
            "act_1", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 0)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_2 = ABILITY_TYPES.register(
            "act_2", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 1)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_3 = ABILITY_TYPES.register(
            "act_3", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 2)));
    public static final DeferredHolder<AbilityType<?>, AbilityType<ActSelectAbility>> SELECT_ACT_4 = ABILITY_TYPES.register(
            "act_4", key -> new AbilityType<>(key, (AbilityType<ActSelectAbility> abilityType, AbilityId abilityId) -> new ActSelectAbility(abilityType, abilityId, 3)));

    public static final DeferredHolder<AbilityType<?>, AbilityType<ShootNailAbility>> SHOOT_NAIL = ABILITY_TYPES.register(
            "shoot_nail", key -> new AbilityType<>(key, ShootNailAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<ChargeNailSpinAbility>> CHARGE_NAIL_SPIN = ABILITY_TYPES.register(
            "charge_nail_spin", key -> new AbilityType<>(key, ChargeNailSpinAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<TuskGoldenRectangleAbility>> GOLDEN_RECTANGLE = ABILITY_TYPES.register(
			"golden_rectangle", key -> new AbilityType<>(key, TuskGoldenRectangleAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ShootYourselfAbility>> SHOOT_YOURSELF = ABILITY_TYPES.register(
			"shoot_yourself", key -> new AbilityType<>(key, ShootYourselfAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<NailScratchAbility>> NAIL_SCRATCH = ABILITY_TYPES.register(
			"nail_scratch", key -> new AbilityType<>(key, NailScratchAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<NailBarrageAbility>> NAIL_BARRAGE = ABILITY_TYPES.register(
			"nail_barrage", key -> new AbilityType<>(key, NailBarrageAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<CreateWormholeAbility>> CREATE_WORMHOLE = ABILITY_TYPES.register(
			"create_wormhole", key -> new AbilityType<>(key, CreateWormholeAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<PartWormholeAbility>> ARM_WORMHOLE = ABILITY_TYPES.register(
			"arm_wormhole", key -> new AbilityType<>(key, (AbilityType<PartWormholeAbility> abilityType, AbilityId abilityId) -> new PartWormholeAbility(abilityType, abilityId, false)));

	public static final DeferredHolder<AbilityType<?>, AbilityType<PartWormholeAbility>> HEAD_WORMHOLE = ABILITY_TYPES.register(
			"head_wormhole", key -> new AbilityType<>(key, (AbilityType<PartWormholeAbility> abilityType, AbilityId abilityId) -> new PartWormholeAbility(abilityType, abilityId, true)));

	public static final DeferredHolder<AbilityType<?>, AbilityType<InfiniteRotationNailAbility>> INFINITE_ROTATION_NAIL = ABILITY_TYPES.register(
			"infinite_rotation_nail", key -> new AbilityType<>(key, InfiniteRotationNailAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<Act4ModeAbility>> ACT4_MODE = ABILITY_TYPES.register(
			"act4_mode", key -> new AbilityType<>(key, Act4ModeAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<InfiniteRotationBarrageAbility>> INFINITE_ROTATION_BARRAGE = ABILITY_TYPES.register(
			"infinite_rotation_barrage", key -> new AbilityType<>(key, InfiniteRotationBarrageAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<SpaceDistortionAbility>> SPACE_DISTORTION = ABILITY_TYPES.register(
			"space_distortion", key -> new AbilityType<>(key, SpaceDistortionAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityPunchAbility>> TUSK_PUNCH = ABILITY_TYPES.register(
			"tusk_punch", key -> new AbilityType<>(key, (AbilityType<StandEntityPunchAbility> abilityType, AbilityId abilityId) -> new StandEntityPunchAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityBarrageAbility>> TUSK_BARRAGE = ABILITY_TYPES.register(
			"tusk_barrage", key -> new AbilityType<>(key, (AbilityType<StandEntityBarrageAbility> abilityType, AbilityId abilityId) -> new StandEntityBarrageAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityHeavyPunchAbility>> TUSK_HEAVY_PUNCH = ABILITY_TYPES.register(
			"tusk_heavy_punch", key -> new AbilityType<>(key, (AbilityType<StandEntityHeavyPunchAbility> abilityType, AbilityId abilityId) -> new StandEntityHeavyPunchAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));
    public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityGuardAbility>> TUSK_GUARD = ABILITY_TYPES.register(
            "tusk_guard", key -> new AbilityType<>(key, (AbilityType<StandEntityGuardAbility> abilityType, AbilityId abilityId) -> new StandEntityGuardAbility(abilityType, abilityId) {
                @Override
                public boolean isAbilityAvailable(Power<?> context) {
                    return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 /*&& !TuskAbility.isAct4ShootMode(context.getUser())*/;
                }
            }));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityGrabAbility>> TUSK_GRAB = ABILITY_TYPES.register(
			"tusk_grab", key -> new AbilityType<>(key, (AbilityType<StandEntityGrabAbility> abilityType, AbilityId abilityId) -> new StandEntityGrabAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityManualControlToggle>> TUSK_MANUAL_CONTROL = ABILITY_TYPES.register(
			"tusk_manual_control", key -> new AbilityType<>(key, (AbilityType<StandEntityManualControlToggle> abilityType, AbilityId abilityId) -> new StandEntityManualControlToggle(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3;
				}
			}));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityHeavyPunchChargedAbility>> TUSK_HEAVY_CHARGED = ABILITY_TYPES.register(
			"tusk_heavy_charged", key -> new AbilityType<>(key, (AbilityType<StandEntityHeavyPunchChargedAbility> abilityType, AbilityId abilityId) -> new StandEntityHeavyPunchChargedAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));
	public static final DeferredHolder<AbilityType<?>, AbilityType<StandEntityBlockTossAbility>> TUSK_BLOCK_TOSS = ABILITY_TYPES.register(
			"tusk_block_toss", key -> new AbilityType<>(key, (AbilityType<StandEntityBlockTossAbility> abilityType, AbilityId abilityId) -> new StandEntityBlockTossAbility(abilityType, abilityId) {
				@Override
				public boolean isAbilityAvailable(Power<?> context) {
					return super.isAbilityAvailable(context) && ActDataStandEffect.currentAct(StandPower.get(context.getUser())) == 3 && !TuskAbility.isAct4ShootMode(context.getUser());
				}
			}));

    // <================================== Boku No Rhythm Wo Kiitekure ==================================>
    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombAbility>> BNRWK_BOMB = ABILITY_TYPES.register(
            "bnrwk_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombOnItemAbility>> BNRWK_ITEM_BOMB = ABILITY_TYPES.register(
            "bnrwk_item_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombOnItemAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceParticleBombAbility>> BNRWK_PARTICLE_BOMB = ABILITY_TYPES.register(
            "bnrwk_particle_bomb", key -> new AbilityType<>(key, BNRWKPlaceParticleBombAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<BNRWKPlaceBombOnInventoryItemAbility>> BNRWK_INVENTORY_ITEM_BOMB = ABILITY_TYPES.register(
            "bnrwk_inventory_item_bomb", key -> new AbilityType<>(key, BNRWKPlaceBombOnInventoryItemAbility::new));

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

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredReelAbility>> WIRED_REEL = ABILITY_TYPES.register(
			"wired_reel", key -> new AbilityType<>(key, WiredReelAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredSlapAbility>> WIRED_SLAP = ABILITY_TYPES.register(
			"wired_slap", key -> new AbilityType<>(key, WiredSlapAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredNextBaitAbility>> WIRED_NEXT_BAIT = ABILITY_TYPES.register(
			"wired_next_bait", key -> new AbilityType<>(key, WiredNextBaitAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<WiredSendAwayAbility>> WIRED_SEND_AWAY = ABILITY_TYPES.register(
			"wired_send_away", key -> new AbilityType<>(key, WiredSendAwayAbility::new));

	// <================================== Civil War ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<CivilWarGetGuiltAbility>> CIVIL_WAR_GET_GUILT = ABILITY_TYPES.register(
			"civil_war_get_guilt", key -> new AbilityType<>(key, CivilWarGetGuiltAbility::new));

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
			"sm_claw_slash", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPunchAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPunchAbility(abilityType, abilityId, false, 5, 3.5, 1)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersBarrageAbility>> SM_CLAW_BARRAGE = ABILITY_TYPES.register(
			"sm_claw_barrage", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersBarrageAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersBarrageAbility(abilityType, abilityId, false, 1.5F, 3.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersPunchAbility>> SM_PUNCH = ABILITY_TYPES.register(
			"sm_punch", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersPunchAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersPunchAbility(abilityType, abilityId, true, 8, 4.5, 1.5F)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersBarrageAbility>> SM_BARRAGE = ABILITY_TYPES.register(
			"sm_barrage", key -> new AbilityType<>(key, (AbilityType<ScaryMonstersBarrageAbility> abilityType, AbilityId abilityId) -> new ScaryMonstersBarrageAbility(abilityType, abilityId, true, 2.5F, 4.5)));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersBiteAbility>> SM_BITE = ABILITY_TYPES.register(
			"sm_bite", key -> new AbilityType<>(key, ScaryMonstersBiteAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersTailSwipeAbility>> SM_TAIL_SWIPE = ABILITY_TYPES.register(
			"sm_tail_swipe", key -> new AbilityType<>(key, ScaryMonstersTailSwipeAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersClawStrikeAbility>> SM_CLAW_STRIKE = ABILITY_TYPES.register(
			"sm_claw_strike", key -> new AbilityType<>(key, ScaryMonstersClawStrikeAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersMakeMinionAbility>> SM_MAKE_MINION = ABILITY_TYPES.register(
			"sm_make_minion", key -> new AbilityType<>(key, ScaryMonstersMakeMinionAbility::new));
//	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersMakeItemMinionAbility>> SM_MAKE_ITEM_MINION = ABILITY_TYPES.register(
//			"sm_make_item_minion", key -> new AbilityType<>(key, ScaryMonstersMakeItemMinionAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<ScaryMonstersRevertMinionAbility>> SM_REVERT_MINION = ABILITY_TYPES.register(
			"sm_revert_minion", key -> new AbilityType<>(key, ScaryMonstersRevertMinionAbility::new));

	// <================================== In a Silent Way ==================================>
	public static final DeferredHolder<AbilityType<?>, AbilityType<SoundPunchAbility>> SOUND_PUNCH = ABILITY_TYPES.register(
			"da_wae_punch", key -> new AbilityType<>(key, SoundPunchAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<SoundBarrageAbility>> SOUND_BARRAGE = ABILITY_TYPES.register(
			"da_wae_barrage", key -> new AbilityType<>(key, SoundBarrageAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<OpenSoundScreenAbility>> SOUND_SCREEN = ABILITY_TYPES.register(
			"da_wae_screen", key -> new AbilityType<>(key, OpenSoundScreenAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<InventorySoundStorageAbility>> SOUND_INVENTORY = ABILITY_TYPES.register(
			"da_wae_inventory", key -> new AbilityType<>(key, InventorySoundStorageAbility::new));
	public static final DeferredHolder<AbilityType<?>, AbilityType<OffHandSoundStorageAbility>> SOUND_OFFHAND = ABILITY_TYPES.register(
			"da_wae_offhand", key -> new AbilityType<>(key, OffHandSoundStorageAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<DeleteSoundsEffects>> SOUND_REMOVE = ABILITY_TYPES.register(
			"da_wae_remove", key -> new AbilityType<>(key, DeleteSoundsEffects::new));

    // <================================== Other ==================================>

    public static final DeferredHolder<AbilityType<?>, AbilityType<GiveSpinAbility>> _PLACEHOLDER = ABILITY_TYPES.register(
			"sbr_placeholder", key -> new AbilityType<>(key, GiveSpinAbility::new));

	public static final DeferredHolder<AbilityType<?>, AbilityType<ZipUnzipAbility>> TEST_ZIP_UNZIP = ABILITY_TYPES.register(
			"test_zip_unzip", key -> new AbilityType<>(key, ZipUnzipAbility::new));
}
