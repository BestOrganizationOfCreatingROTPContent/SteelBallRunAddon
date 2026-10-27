package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.devil_palm.client.DevilPalmVisualsRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true, require = 1)
    private void ripples_balls$noCloudsUnderDevilSky(CallbackInfo ci) {
        if (DevilPalmVisualsRenderer.getIntensity(1) > 0) ci.cancel();
    }
}
