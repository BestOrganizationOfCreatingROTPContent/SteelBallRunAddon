package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ChocolateDiscoStandEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.OwnSoundEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.SoundCloudEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.effect.InfiniteRotationEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.BlademailEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.*;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonStandEffects {
	public static final DeferredRegister<EntityCustomEffectType<?>> STAND_EFFECT_TYPES = DeferredRegister.create(JojoRegistries.STAND_EFFECTS_REG, RipplesAddon.MOD_ID);

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<MagnifyParticlesEffect>> EFFECT_MAGNIFY_PARTICLES = STAND_EFFECT_TYPES.register(
            "tomb_of_the_boom_magnify_particles", key -> new EntityCustomEffectType<>(key, MagnifyParticlesEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<MagnetBindingEffect>> EFFECT_MAGNET_BINDING = STAND_EFFECT_TYPES.register(
			"tomb_of_the_boom_effect_magnet", key -> new EntityCustomEffectType<>(key, MagnetBindingEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<EntityMagnetsEffect>> EFFECT_ENTITY_MAGNETS = STAND_EFFECT_TYPES.register(
			"tomb_of_the_boom_entity_magnets", key -> new EntityCustomEffectType<>(key, EntityMagnetsEffect::new));
	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<BlademailEffect>> EFFECT_BLADEMAIL = STAND_EFFECT_TYPES.register(
			"tomb_of_the_boom_blademail", key -> new EntityCustomEffectType<>(key, BlademailEffect::new));
    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<GuardDisassembleEffect>> EFFECT_GUARD_DISASSEMBLE = STAND_EFFECT_TYPES.register(
            "tomb_of_the_boom_guard_disassemble", key -> new EntityCustomEffectType<>(key, GuardDisassembleEffect::new));

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<BNRWKBombEffect>> EFFECT_BNRWK_BOMB = STAND_EFFECT_TYPES.register(
            "bnrwk_bomb", key -> new EntityCustomEffectType<>(key, effectType -> new BNRWKBombEffect(effectType, 0)));

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<ActDataStandEffect>> ACT_DATA = STAND_EFFECT_TYPES.register(
            "act_data", key -> new EntityCustomEffectType<>(key, ActDataStandEffect::new));
    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<InfiniteRotationEffect>> INFINITE_ROTATION = STAND_EFFECT_TYPES.register(
            "infinite_rotation", key -> new EntityCustomEffectType<>(key, InfiniteRotationEffect::new));

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<ChocolateDiscoStandEffect>> CHOCOLATE_DISCO = STAND_EFFECT_TYPES.register(
			"chocolate_disco", key -> new EntityCustomEffectType<>(key, ChocolateDiscoStandEffect::new));

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<OwnSoundEffect>> OWN_SOUND = STAND_EFFECT_TYPES.register(
			"own_sound", key -> new EntityCustomEffectType<>(key, OwnSoundEffect::new));

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<SoundCloudEffect>> SILENT_WAY = STAND_EFFECT_TYPES.register(
			"silent_way", key -> new EntityCustomEffectType<>(key, SoundCloudEffect::new));

	public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<WiredPortalEffect>> WIRED_PORTAL = STAND_EFFECT_TYPES.register(
			"wired_portal", key -> new EntityCustomEffectType<>(key, WiredPortalEffect::new));
}
