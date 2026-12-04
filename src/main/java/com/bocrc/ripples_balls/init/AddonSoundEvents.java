package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonSoundEvents {
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, RipplesAddon.MOD_ID);

	public static final DeferredHolder<SoundEvent, SoundEvent> SPRAY = SOUNDS.register("spray", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> SHAKE = SOUNDS.register("shake", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> ABSORB = SOUNDS.register("absorb", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> TWENTY_REDIRECT = SOUNDS.register("twenty_redirect", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TWENTY_REDIRECT_PROJECTILE = SOUNDS.register("twenty_redirect_projectile", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_SHOT = SOUNDS.register("tusk_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_CHARGE = SOUNDS.register("tusk_charge", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_CHARGE_LOOP = SOUNDS.register("tusk_charge_loop", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_ACT1_SUMMON = SOUNDS.register("tusk_act1_summon", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_ACT1_UNSUMMON = SOUNDS.register("tusk_act1_unsummon", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_CRY = SOUNDS.register("tusk_cry", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_CRY_ACT1 = SOUNDS.register("tusk_cry_act1", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_SCRATCH = SOUNDS.register("tusk_scratch", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_WORMHOLE_OPEN = SOUNDS.register("tusk_wormhole_open", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> TUSK_WORMHOLE_CLOSE = SOUNDS.register("tusk_wormhole_close", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> GUN_SHOT = SOUNDS.register("gun_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> GUN_NO_AMMO = SOUNDS.register("gun_no_ammo", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> GUN_RELOAD = SOUNDS.register("gun_reload", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_SHOT = SOUNDS.register("revolver_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_NO_AMMO = SOUNDS.register("revolver_no_ammo", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_RELOAD = SOUNDS.register("revolver_reload", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_ROUND_LOAD = SOUNDS.register("revolver_round_load", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> REVOLVER_RELOAD_CLOSE = SOUNDS.register("revolver_reload_close", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> SHOTGUN_SHOT = SOUNDS.register("shotgun_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> SHOTGUN_NO_AMMO = SOUNDS.register("shotgun_no_ammo", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> SHOTGUN_RELOAD = SOUNDS.register("shotgun_reload", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WINCHESTER_SHOT = SOUNDS.register("winchester_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WINCHESTER_NO_AMMO = SOUNDS.register("winchester_no_ammo", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WINCHESTER_RELOAD = SOUNDS.register("winchester_reload", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WINCHESTER_ROUND_LOAD = SOUNDS.register("winchester_round_load", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_CATCH = SOUNDS.register("steel_ball_catch", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_CHARGE = SOUNDS.register("steel_ball_charge", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_CHARGE_LONG = SOUNDS.register("steel_ball_charge_long", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_SPINNING = SOUNDS.register("steel_ball_spinning", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_FLYING = SOUNDS.register("steel_ball_flying", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_HIT = SOUNDS.register("steel_ball_hit", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_IMPACT = SOUNDS.register("steel_ball_impact", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> STEEL_BALL_DAMAGED = SOUNDS.register("steel_ball_damaged", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> BNRWK_BOMB_TICKING = SOUNDS.register("bnrwk_bomb_ticking", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> BNRWK_BOMB_POP = SOUNDS.register("bnrwk_bomb_pop", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> WIRED_SHOT = SOUNDS.register("wired_shot", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WIRED_REEL_START = SOUNDS.register("wired_reel_start", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> WIRED_REEL_LOOP = SOUNDS.register("wired_reel_loop", SoundEvent::createVariableRangeEvent);

	public static final DeferredHolder<SoundEvent, SoundEvent> CHOCOLATE_DISCO_SLOT_CHANGE = SOUNDS.register("chocolate_disco_slot_change", SoundEvent::createVariableRangeEvent);
}
