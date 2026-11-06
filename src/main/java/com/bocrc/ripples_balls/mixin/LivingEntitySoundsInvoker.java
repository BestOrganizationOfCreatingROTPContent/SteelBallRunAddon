package com.bocrc.ripples_balls.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntitySoundsInvoker {
    @Invoker("getHurtSound")
    SoundEvent ripples_balls$getHurtSound(DamageSource damageSource);

    @Invoker("getDeathSound")
    SoundEvent ripples_balls$getDeathSound();
}
