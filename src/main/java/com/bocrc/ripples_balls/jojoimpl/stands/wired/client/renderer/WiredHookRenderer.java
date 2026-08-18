package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer;

import org.jetbrains.annotations.Nullable;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.util.WiredRenderUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.util.functions.MathUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class WiredHookRenderer extends SimpleEntityRenderer<WiredHookEntity, SimpleEntityModel<WiredHookEntity>> {
    public WiredHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0;
        initResourceModel(RipplesAddon.resLoc("wired_hook"), SimpleEntityModel::new, false);
        initTexture(RipplesAddon.resLoc("textures/entity/wired_hook.png"), false);
    }

    @Override
    public void render(WiredHookEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);

        Vec3 start = cableStart(entity, partialTick);
        if (start == null) return;

        Vec3 hookPos = MathUtil.lerpVector(partialTick, entity.xo, entity.yo, entity.zo, entity.getX(), entity.getY(), entity.getZ());
        Vec3 local = start.subtract(hookPos);
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        boolean taut = entity.isLatched();
        WiredRenderUtil.cable(poseStack, consumer, local, Vec3.ZERO, taut ? 0xFFD9E0E8 : 0xFF8D949B, taut ? 0.015F : 0.04F, 12);
        if (taut) WiredRenderUtil.cable(poseStack, consumer, local, Vec3.ZERO, 0x6FFFFFFF, 0, 8);
    }

    @Nullable
    private Vec3 cableStart(WiredHookEntity entity, float partialTick) {
        if (entity.isPortal()) return Vec3.atCenterOf(entity.getAnchor());

        LivingEntity owner = entity.getOwner();
        return owner == null ? null : WiredRenderUtil.mouthPos(owner, partialTick);
    }
}
