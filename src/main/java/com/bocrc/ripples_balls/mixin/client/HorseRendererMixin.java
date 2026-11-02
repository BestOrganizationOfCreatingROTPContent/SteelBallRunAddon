package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HorseRenderer.class)
public class HorseRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/Horse;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getTextureLocation(Horse horse, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation coat = HorseClothesLayer.getHorseTexture(horse);
        if (coat != null) {
            cir.setReturnValue(coat);
        }
    }
}