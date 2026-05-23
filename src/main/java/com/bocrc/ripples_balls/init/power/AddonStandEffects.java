package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ChocolateDiscoStandEffect;
import com.github.standobyte.jojo.core.JojoRegistries;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonStandEffects {
	public static final DeferredRegister<EntityCustomEffectType<?>> STAND_EFFECT_TYPES = DeferredRegister.create(JojoRegistries.STAND_EFFECTS_REG, RipplesAddon.MOD_ID);

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<ChocolateDiscoStandEffect>> CHOCOLATE_DISCO = STAND_EFFECT_TYPES.register(
			"chocolate_disco", key -> new EntityCustomEffectType<>(key, ChocolateDiscoStandEffect::new));
}