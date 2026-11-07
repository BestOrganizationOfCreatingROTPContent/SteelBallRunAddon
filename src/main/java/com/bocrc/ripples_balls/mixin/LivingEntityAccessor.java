package com.bocrc.ripples_balls.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("dead")
    boolean ripples_balls$isDead();

    @Accessor("dead")
    void ripples_balls$setDead(boolean dead);
}
