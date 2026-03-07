package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.AddonFirstPersonRender;
import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.ItemSpinCharge;
import com.github.standobyte.jojo.client.item.custommodel.CustomItemRenderer;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SteelBallRenderer extends CustomItemRenderer {
    private float rotation;

    public SteelBallRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("steel_ball"), RipplesAddon.resLoc("textures/item/steel_ball.png"));
        this.rotation = 0;
    }

    private void updateTexture(ItemSpinCharge spinCharge) {
        if (spinCharge.isGoldenRectangle() && spinCharge.getSpinCharge() > 25){
            this.texture = RipplesAddon.resLoc("textures/item/steel_ball_charged.png");
        }
        else {
            this.texture = RipplesAddon.resLoc("textures/item/steel_ball.png");
        }
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        ItemSpinCharge spinCharge = itemStack.get(AddonItemDataComponents.SPIN_CHARGE.get());
        if (!Minecraft.getInstance().isPaused() && !Minecraft.getInstance().level.tickRateManager().isFrozen()){
            spinCharge.updateRotation();
        }
        updateTexture(spinCharge);
        if (spinCharge.isGoldenRectangle() && spinCharge.getSpinCharge() > 25){
            light = 255;
        }
        this.rotation = spinCharge.getRotationDegrees();
        poseStack.popPose();
        switch (displayContext){
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND:
                poseStack.translate(0, -1.2F, -0.4F);
                break;
            case GUI:
                poseStack.translate(0, -2.4F, 0);
                poseStack.rotateAround(Axis.XP.rotationDegrees(25), 0, -0.1F, 0);
                poseStack.rotateAround(Axis.YP.rotationDegrees(-30), 0, -0.1F, 0);
                poseStack.scale(2, 2, 2);
                break;
            case FIXED:
                poseStack.translate(0F, -2.7F, 0F);
                poseStack.scale(2, 2, 2);
                break;
            case GROUND:
                poseStack.translate(0, -1.35F, 0F);
                poseStack.rotateAround(Axis.XP.rotationDegrees(90), 0, 1.35F, 0);
                break;
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND:
            default:
                poseStack.translate(0, -1.45F, 0F);
                break;
        }
        poseStack.rotateAround(Axis.ZP.rotationDegrees(rotation), 0, 1.35F, 0);
        poseStack.pushPose();
        doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
    }

    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
        if (displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            Minecraft instance = Minecraft.getInstance();
            float partialTick = instance.getTimer().getGameTimeDeltaTicks();
            Entity povEntity = instance.cameraEntity;
            if (povEntity != null) {
                if (povEntity instanceof LivingEntity entity) {
                    InteractionHand swingOrMainHand = MoreObjects.firstNonNull(entity.swingingArm, InteractionHand.MAIN_HAND);
                    HumanoidArm side = AddonFirstPersonRender.HAfromDisplayContext(displayContext);
                    float swingAnim = entity.getAttackAnim(partialTick);
                    float swingProgress = swingOrMainHand == InteractionHand.OFF_HAND ? swingAnim : 0.0F;
                    poseStack.rotateAround(Axis.ZP.rotationDegrees(-rotation), 0, 1.35F, 0);
                    poseStack.translate(side == HumanoidArm.RIGHT ? -0.3 : 0.3, 0.8, 0.6);
                    poseStack.rotateAround(Axis.XP.rotationDegrees(-45F), 0, 0, 0);
                    poseStack.rotateAround(Axis.YP.rotationDegrees(180), 0, 0F, 0);
                    AddonFirstPersonRender.getInstance().renderEntityArm(entity, partialTick, displayContext, swingProgress, poseStack, renderTypeBuffer, light);
                }
            }
        }
    }


    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack,
                            MultiBufferSource renderTypeBuffer, int light, int overlay, int color) {
        VertexConsumer vertexBuilder = ItemRenderer.getFoilBufferDirect(
                renderTypeBuffer, renderType(texture), false, itemStack.hasFoil());
        model.modelRoot.render(poseStack, vertexBuilder, light, overlay, color);
    }
}

