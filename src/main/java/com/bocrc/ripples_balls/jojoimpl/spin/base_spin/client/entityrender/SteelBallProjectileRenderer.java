package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.client.projectiletracer.TrailRenderer;
import com.bocrc.ripples_balls.client.renderitem.WreckingBallRenderer;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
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
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class SteelBallProjectileRenderer extends EntityRenderer<SteelBallProjectile> {
    private final TrailRenderer trailRenderer;

    public SteelBallProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.trailRenderer = new TrailRenderer();
    }

    public void render(SteelBallProjectile entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2) {
            int tracerColor = FastColor.ARGB32.color(248, 212, 86);
            poseStack.pushPose();
            trailRenderer.renderTrail(entity, poseStack, ClientUtil.MAX_LIGHT, partialTicks, tracerColor, 0.5F, 0.2F, buffer);
            poseStack.popPose();
            ItemSpinCharge charge = entity.getItem().get(AddonItemComponents.SPIN_CHARGE.get());
            float rotation = charge != null ? charge.getRotationDegrees(partialTicks) : 0;
            float spinCharge = charge != null ? charge.getSpinCharge() : 0;
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

            WreckingBallRenderer._hideSatellites = entity.isSatellitesReleased();
            IClientItemExtensions.of(entity.getItem()).getCustomRenderer().renderByItem(entity.getItem(), ItemDisplayContext.GROUND, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            WreckingBallRenderer._hideSatellites = false;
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
