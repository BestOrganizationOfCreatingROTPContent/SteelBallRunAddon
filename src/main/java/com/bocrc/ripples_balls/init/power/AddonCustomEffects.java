package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.SpinRotatedCustomEffect;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonCustomEffects {
    public static final DeferredRegister<EntityCustomEffectType<?>> CUSTOM_EFFECT_TYPES = DeferredRegister.create(JojoRegistries.ENTITY_CUSTOM_EFFECTS_REG, RipplesAddon.MOD_ID);

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<AttackRedirectCustomEffect>> REDIRECT_ATTACK = CUSTOM_EFFECT_TYPES.register(
            "attack_redirect", key -> new EntityCustomEffectType<>(key, AttackRedirectCustomEffect::new));

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<AirLensCustomEffect>> AIR_LENS = CUSTOM_EFFECT_TYPES.register(
            "air_lens", key -> new EntityCustomEffectType<>(key, AirLensCustomEffect::new));

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<SpinRotatedCustomEffect>> SPIN_ROTATED = CUSTOM_EFFECT_TYPES.register(
            "spin_rotated", key -> new EntityCustomEffectType<>(key, SpinRotatedCustomEffect::new));

}
