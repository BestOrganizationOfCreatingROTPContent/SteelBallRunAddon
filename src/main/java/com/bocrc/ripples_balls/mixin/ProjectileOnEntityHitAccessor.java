package com.bocrc.ripples_balls.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(value = Projectile.class)
public interface ProjectileOnEntityHitAccessor {
    @Invoker("onHitEntity")
    void invokeOnHitEntity(EntityHitResult result);
}
