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
}
