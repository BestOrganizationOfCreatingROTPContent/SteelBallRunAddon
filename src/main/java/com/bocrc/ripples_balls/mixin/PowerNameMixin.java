package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.powersystem.Power;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Power.class, remap = false)
public class PowerNameMixin {
    @Inject(method = "getName()Lnet/minecraft/network/chat/Component;", at = @At("RETURN"), cancellable = true, remap = false)
    private void ripples_balls$temporaryStandName(CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(CorpseData.withTemporaryMark((Power<?>) (Object) this, cir.getReturnValue()));
    }
}