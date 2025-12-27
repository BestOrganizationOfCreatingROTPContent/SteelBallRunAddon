package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import com.github.standobyte.jojo.core.JojoRegistries;

import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonStandEffects {
	public static final DeferredRegister<StandEffectType<?>> STAND_EFFECT_TYPES = DeferredRegister.create(JojoRegistries.STAND_EFFECTS_REG, SteelBallRipplesAddon.MOD_ID);

}