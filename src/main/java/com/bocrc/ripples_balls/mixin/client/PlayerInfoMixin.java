package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public class PlayerInfoMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void ripples_balls$getSkin(CallbackInfoReturnable<PlayerSkin> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mc.level.getPlayerByUUID(((PlayerInfo) (Object) this).getProfile().getId()) instanceof AbstractClientPlayer player) {
            PlayerSkin disguise = TotBClientHandler.getDisguiseSkin(player);
            if (disguise != null) {
                cir.setReturnValue(disguise);
            }
        }
    }
}