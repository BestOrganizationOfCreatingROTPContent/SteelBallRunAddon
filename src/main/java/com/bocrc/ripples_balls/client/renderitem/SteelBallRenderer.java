package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.AddonFirstPersonRender;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.ResourceModelEntry;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class SteelBallRenderer extends CustomItemRenderer {
    private float rotation;

    private ResourceModelEntry visualsModel;

    public SteelBallRenderer(Minecraft mc) {
        this(mc, RipplesAddon.resLoc("steel_ball_no_visuals"), RipplesAddon.resLoc("steel_ball_visuals"), RipplesAddon.resLoc("textures/item/steel_ball_uncolored.png"));
    }

    protected SteelBallRenderer(Minecraft mc, ResourceLocation model, ResourceLocation visualsModel, ResourceLocation texture) {
        super(mc, model, texture);
        this.visualsModel = RotpGeckoModelLoader.getInstance().getModelContainer(visualsModel);
        this.rotation = 0;
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        ItemSpinCharge spinCharge = itemStack.get(AddonItemComponents.SPIN_CHARGE.get());
        DyedItemColor color = itemStack.get(DataComponents.DYED_COLOR);
        float partialTick = ClientUtil.partialTick();
        this.rotation = spinCharge != null && !Minecraft.getInstance().isPaused() && !Minecraft.getInstance().level.tickRateManager().isFrozen() ? spinCharge.getRotationDegrees(partialTick) : 0;
        poseStack.popPose();
        switch (displayContext){
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND:
                poseStack.translate(0, -0.8F, -0.4F);
                poseStack.scale(0.7f, 0.7f, 0.7f);
                break;
            case GUI:
                poseStack.translate(0, -1.65F, 0);
                poseStack.rotateAround(Axis.XP.rotationDegrees(25), 0, -0.1F, 0);
                poseStack.rotateAround(Axis.YP.rotationDegrees(-30), 0, -0.1F, 0);
                poseStack.scale(1.4f, 1.4f, 1.4f);
                break;
            case FIXED:
                poseStack.translate(0F, -2F, 0F);
                poseStack.scale(1.4f, 1.4f, 1.4f);
                break;
            case GROUND:
                poseStack.translate(0, -1F, 0F);
                poseStack.rotateAround(Axis.XP.rotationDegrees(90), 0, 1F, 0);
                poseStack.scale(0.7f, 0.7f, 0.7f);
                break;
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND:
            default:
                poseStack.translate(0, -1.05F, -0.078F);
                poseStack.scale(0.7f, 0.7f, 0.7f);
                break;
        }
        poseStack.rotateAround(Axis.ZP.rotationDegrees(rotation), 0, 1.35F, 0);
        poseStack.pushPose();
        renderVisuals(spinCharge, poseStack, renderTypeBuffer, light, overlay);
        doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay, color != null ? FastColor.ARGB32.opaque(color.rgb()) : 0xFFFFFFFF);
    }


    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay, int color) {
        doRenderWithColor(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay, color);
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


    protected void doRenderWithColor(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack,
                            MultiBufferSource renderTypeBuffer, int light, int overlay, int color) {
        VertexConsumer vertexBuilder = ItemRenderer.getFoilBufferDirect(
                renderTypeBuffer, renderType(texture), false, itemStack.hasFoil());
        if (model.getModelRoot() != null) {
            model.getModelRoot().render(poseStack, vertexBuilder, light, overlay, color);
        }
    }

    private void renderVisuals(ItemSpinCharge spinCharge, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay){
        if (spinCharge == null) return;
        VertexConsumer vertexBuilder = ItemRenderer.getFoilBufferDirect(
                renderTypeBuffer, renderType(RipplesAddon.resLoc("textures/item/steel_ball_visuals.png")), false, true);
        if (spinCharge.isGoldenRectangle() && spinCharge.getSpinCharge() >= 25){
            light = 255;
            if (visualsModel.getModelRoot() != null) {
                visualsModel.getModelRoot().render(poseStack, vertexBuilder, light, overlay, 0xFFFFFFFF);
            }
        }
    }
}

