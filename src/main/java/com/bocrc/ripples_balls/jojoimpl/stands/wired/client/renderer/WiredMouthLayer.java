package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.util.WiredRenderUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class WiredMouthLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final int CABLE_COLOR = 0x9FB0B7BE;
    private static final int HOOK_COLOR = 0xC0D5DCE4;

    public WiredMouthLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    // я пьяный?
    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!hasWired(entity)) return;

        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        poseStack.translate(0, -0.055F, -0.245F);

        for (float side : new float[] {-0.045F, 0.045F}) {
            Vec3 start = new Vec3(side, -0.005, 0);
            Vec3 end = new Vec3(side * 1.3F, 0.01, -0.11);
            WiredRenderUtil.cable(poseStack, consumer, start, end, CABLE_COLOR, 0, 5);
            WiredRenderUtil.cross(poseStack, consumer, end, 0.02F, HOOK_COLOR);
        }
        poseStack.popPose();
    }

    private static boolean hasWired(LivingEntity entity) {
        StandPower power = StandPower.get(entity);
        return power != null && power.getPowerType() == AddonStands.WIRED.get() && power.isSummoned();
    }
}
