package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import net.minecraft.client.renderer.entity.ChestedHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChestedHorseRenderer.class)
public class ChestedHorseRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/AbstractChestedHorse;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getTextureLocation(AbstractChestedHorse horse, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation coat = HorseClothesLayer.getHorseTexture(horse);
        if (coat != null) {
            cir.setReturnValue(coat);
        }
    }
}