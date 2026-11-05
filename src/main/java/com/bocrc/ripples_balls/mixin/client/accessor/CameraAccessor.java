package com.bocrc.ripples_balls.mixin.client.accessor;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {
    @Accessor("eyeHeight")
    float ripples_balls$eyeHeight();

    @Accessor("eyeHeightOld")
    float ripples_balls$eyeHeightOld();
}
