package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.HemispatialNeglectClient;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class HemispatialNeglectSoundEngineMixin {
    @ModifyVariable(method = "play", at = @At("STORE"), ordinal = 2)
    private float ripples_balls$muteLeftOnPlay(float volume, SoundInstance sound) {
        return HemispatialNeglectClient.soundVolume(sound, volume);
    }

    @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F", at = @At("RETURN"), cancellable = true)
    private void ripples_balls$muteLeftOnTick(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(HemispatialNeglectClient.soundVolume(sound, cir.getReturnValue()));
    }
}
