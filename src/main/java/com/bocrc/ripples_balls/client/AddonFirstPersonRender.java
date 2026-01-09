package com.bocrc.ripples_balls.client;

import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;

public class AddonFirstPersonRender extends FirstPersonRender {
    static AddonFirstPersonRender instance;
    public static void init() { instance = new AddonFirstPersonRender(); }
    public static AddonFirstPersonRender getInstance() { return instance; }

    public void renderEntityArm(LivingEntity entity, float partialTicks, ItemDisplayContext displayContext,
                                  float swingProgress, PoseStack poseStack, MultiBufferSource buffer, int light) {
        float handHeight;
        if (IHfromDisplayContext(entity, displayContext) == InteractionHand.MAIN_HAND){
            handHeight = 1.0F - Mth.lerp(partialTicks, instance.oMainHandHeight, instance.mainHandHeight);
        }
        else {
            handHeight = 1.0F - Mth.lerp(partialTicks, instance.oOffHandHeight, instance.offHandHeight);
        }
        if (entity instanceof AbstractClientPlayer player && getLivingRenderer(entity) instanceof PlayerRenderer playerRenderer){
            if (HAfromDisplayContext(displayContext) == HumanoidArm.RIGHT){
                playerRenderer.renderRightHand(poseStack, buffer, light, player);
            }
            else {
                playerRenderer.renderLeftHand(poseStack, buffer, light, player);
            }
        }
        else {
            FirstPersonRender.renderEntityArm(getLivingRenderer(entity), entity, poseStack, buffer, light, swingProgress, handHeight, HAfromDisplayContext(displayContext));

        }
    }

    public static InteractionHand IHfromDisplayContext(LivingEntity entity, ItemDisplayContext displayContext){
        if (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND){
            return entity.getMainArm() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        }
        else {
            return entity.getMainArm() == HumanoidArm.LEFT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        }
    }
    public static HumanoidArm HAfromDisplayContext(ItemDisplayContext displayContext){
        if (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND){
            return HumanoidArm.RIGHT;
        }
        else {
            return HumanoidArm.LEFT;
        }
    }
}
