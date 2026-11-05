package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import net.minecraft.client.renderer.entity.CamelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.camel.Camel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CamelRenderer.class)
public class CamelRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/camel/Camel;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getTextureLocation(Camel camel, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation coat = HorseClothesLayer.getHorseTexture(camel);
        if (coat != null) {
            cir.setReturnValue(coat);
        }
    }
}
