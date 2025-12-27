package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonSoundEvents {
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, SteelBallRipplesAddon.MOD_ID);

	public static final DeferredHolder<SoundEvent, SoundEvent> SPRAY = SOUNDS.register("spray", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> SHAKE = SOUNDS.register("shake", SoundEvent::createVariableRangeEvent);
	public static final DeferredHolder<SoundEvent, SoundEvent> ABSORB = SOUNDS.register("absorb", SoundEvent::createVariableRangeEvent);
}
