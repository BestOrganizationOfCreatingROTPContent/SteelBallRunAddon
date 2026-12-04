package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer;
import com.github.standobyte.jojo.adventure.character.client.CharacterProfileScreen;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CharacterProfileScreen.class, remap = false)
public class CharacterProfileScreenMixin {
    @Redirect(method = "renderContents", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/powersystem/standpower/StandInstance;getStandName()Lnet/minecraft/network/chat/Component;"), remap = false)
    private Component ripples_balls$temporaryStandName(StandInstance stand, LivingEntity entity, GuiGraphics guiGraphics, int mouseX, int mouseY, LivingEntity user, boolean knownStand, boolean knownUser, boolean knownStats) {
        return CorpseData.withTemporaryMark(StandPower.get(entity), stand.getStandName());
    }

    @Inject(method = "renderEntity", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"), remap = false)
    private static void ripples_balls$renderMobDisguise(LivingEntityRenderer<?, ?> renderer, LivingEntity entity, float entityYaw, float ticks, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (renderer.getModel() instanceof HumanoidModel<?> model) {
            DisguiseLayer.renderMobInGui(entity, model, null, poseStack, buffer, packedLight);
        }
    }
}
