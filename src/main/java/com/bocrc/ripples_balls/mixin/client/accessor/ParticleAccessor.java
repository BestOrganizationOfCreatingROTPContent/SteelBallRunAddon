package com.bocrc.ripples_balls.mixin.client.accessor;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface ParticleAccessor {
    @Accessor("x")
    double ripples_balls$x();

    @Accessor("y")
    double ripples_balls$y();

    @Accessor("z")
    double ripples_balls$z();

    @Accessor("xd")
    double ripples_balls$xd();

    @Accessor("yd")
    double ripples_balls$yd();

    @Accessor("zd")
    double ripples_balls$zd();
}
