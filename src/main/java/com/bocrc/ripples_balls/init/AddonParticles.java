package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, RipplesAddon.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BNRWK_BOMB = PARTICLES.register("bnrwk_bomb", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> IRON_SAND = PARTICLES.register("iron_sand", () -> new SimpleParticleType(false));
}
