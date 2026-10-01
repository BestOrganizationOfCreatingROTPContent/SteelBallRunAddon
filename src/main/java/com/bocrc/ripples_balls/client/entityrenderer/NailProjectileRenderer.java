package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.client.projectiletracer.TrailRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.util.functions.MathUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.FastColor;

public class NailProjectileRenderer extends SimpleEntityRenderer<NailProjectile, SimpleEntityModel<NailProjectile>> {

    private final TrailRenderer trailRenderer;

    public NailProjectileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
        this.trailRenderer = new TrailRenderer();
    }

    @Override
    public void render(NailProjectile entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int tracerColor = FastColor.ARGB32.color(185, 219, 255);
        poseStack.pushPose();
        poseStack.translate(0, 0.2f, 0);
        trailRenderer.renderTrail(entity, poseStack, ClientUtil.MAX_LIGHT, partialTick, tracerColor, 0.5F, 0.05F, buffer);
        poseStack.popPose();
        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);

    }

    @Override
    protected void doRender(NailProjectile entity, SimpleEntityModel<NailProjectile> model, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        model.root().yRot = entity.getRotationDegrees() * MathUtil.DEG_TO_RAD;
        renderModel(entity, model, partialTick, poseStack, buffer.getBuffer(model.renderType(getTextureLocation(entity))), packedLight);
    }


}
