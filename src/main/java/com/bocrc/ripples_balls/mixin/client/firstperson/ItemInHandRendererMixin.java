package com.bocrc.ripples_balls.mixin.client.firstperson;

import com.bocrc.ripples_balls.client.AddonFirstPersonRender;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    public void jojo_ripples$on1stPersonRendererInit(CallbackInfo ci) {
        AddonFirstPersonRender.init();
    }
}
