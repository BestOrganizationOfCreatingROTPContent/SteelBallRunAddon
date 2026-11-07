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

    @Accessor("xo")
    void ripples_balls$setXo(double xo);

    @Accessor("yo")
    void ripples_balls$setYo(double yo);

    @Accessor("zo")
    void ripples_balls$setZo(double zo);

    @Accessor("age")
    int ripples_balls$age();

    @Accessor("age")
    void ripples_balls$setAge(int age);

    @Accessor("alpha")
    float ripples_balls$alpha();

    @Accessor("alpha")
    void ripples_balls$setAlpha(float alpha);

    @Accessor("removed")
    void ripples_balls$setRemoved(boolean removed);
}
