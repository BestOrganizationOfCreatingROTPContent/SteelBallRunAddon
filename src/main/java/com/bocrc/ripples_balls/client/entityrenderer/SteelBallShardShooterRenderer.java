package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallBlockShardShooter;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public class SteelBallShardShooterRenderer extends EntityRenderer<SteelBallBlockShardShooter> {
    private final CustomItemRenderer itemRenderer;

    public SteelBallShardShooterRenderer(EntityRendererProvider.Context context, CustomItemRenderer steelBallRenderer) {
        super(context);
        this.itemRenderer = steelBallRenderer;
    }

    @Override
    public void render(SteelBallBlockShardShooter entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2) {
            ItemSpinCharge charge = entity.getItem().get(AddonItemComponents.SPIN_CHARGE.get());
            float rotation = charge != null ? charge.getRotationDegrees(partialTick) : 0;
            float spinCharge = charge != null ? charge.getSpinCharge() : 0;
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.translate(0, 0.135F, 0);
            this.itemRenderer.renderByItem(entity.getItem(), ItemDisplayContext.GROUND, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            poseStack.translate(0, 1.35F, 0);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(-rotation-spinCharge), 0, 0, 0);
            poseStack.rotateAround(Axis.XP.rotationDegrees(270), 0, 0, 0);
            poseStack.rotateAround(Axis.YP.rotationDegrees(-spinCharge), 0, 0, 0);
            poseStack.translate(0, -0.135F, 0);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SteelBallBlockShardShooter steelBall) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
