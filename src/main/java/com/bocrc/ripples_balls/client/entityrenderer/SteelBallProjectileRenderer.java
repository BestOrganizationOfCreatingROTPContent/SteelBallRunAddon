package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.client.projectiletracer.TrailRenderer;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;

public class SteelBallProjectileRenderer extends EntityRenderer<SteelBallProjectile> {
    private final CustomItemRenderer itemRenderer;

    private final TrailRenderer tracerRenderer;

    public SteelBallProjectileRenderer(EntityRendererProvider.Context context, CustomItemRenderer steelBallRenderer) {
        super(context);
        this.itemRenderer = steelBallRenderer;
        this.tracerRenderer = new TrailRenderer();
    }


    public void render(SteelBallProjectile entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12.25)) {
            int tracerColor = FastColor.ARGB32.color(248, 212, 86);
            poseStack.pushPose();
            poseStack.translate(0, 0.135f, 0);
            tracerRenderer.renderTrail(entity, poseStack, ClientUtil.MAX_LIGHT, partialTicks, tracerColor, 0.5F, 0.2F, buffer);
            poseStack.popPose();
            poseStack.translate(0, 0.135f, 0);
            ItemSpinCharge charge = entity.getItem().get(AddonItemComponents.SPIN_CHARGE.get());
            float rotation = charge != null ? charge.getRotationDegrees() : 0;
            float spinCharge = charge != null ? charge.getSpinCharge() : 0;
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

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
    public ResourceLocation getTextureLocation(SteelBallProjectile steelBallProjectile) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
