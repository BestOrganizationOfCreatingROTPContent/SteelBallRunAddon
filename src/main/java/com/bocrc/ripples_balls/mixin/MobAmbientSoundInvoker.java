package com.bocrc.ripples_balls.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mob.class)
public interface MobAmbientSoundInvoker {
    @Invoker("getAmbientSound")
    SoundEvent ripples_balls$getAmbientSound();
}
