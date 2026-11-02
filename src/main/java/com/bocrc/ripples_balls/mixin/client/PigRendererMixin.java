package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PigRenderer.class)
public class PigRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Pig;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getTextureLocation(Pig pig, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation coat = HorseClothesLayer.getHorseTexture(pig);
        if (coat != null) {
            cir.setReturnValue(coat);
        }
    }
}
