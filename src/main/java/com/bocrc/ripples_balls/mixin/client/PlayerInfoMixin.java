package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.player_disguise.client.PlayerDisguiseClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;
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
            PlayerSkin disguise = PlayerDisguiseClient.getDisguiseSkin(player);
            if (disguise != null) {
                cir.setReturnValue(disguise);
            }
        }
    }

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void ripples_balls$wideUnderMobMask(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin skin = cir.getReturnValue();
        if (skin.model() != PlayerSkin.Model.SLIM || Minecraft.getInstance().level == null) return;
        if (Minecraft.getInstance().level.getPlayerByUUID(((PlayerInfo) (Object) this).getProfile().getId()) instanceof AbstractClientPlayer player
                && player.getItemBySlot(EquipmentSlot.HEAD).has(AddonItemComponents.MEAT_MASK)) {
            cir.setReturnValue(new PlayerSkin(skin.texture(), skin.textureUrl(), skin.capeTexture(), skin.elytraTexture(), PlayerSkin.Model.WIDE, skin.secure()));
        }
    }
}