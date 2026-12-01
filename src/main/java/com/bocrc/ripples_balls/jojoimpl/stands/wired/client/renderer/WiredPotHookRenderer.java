package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredPotHookEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class WiredPotHookRenderer extends SimpleEntityRenderer<WiredPotHookEntity, SimpleEntityModel<WiredPotHookEntity>> {
    public WiredPotHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        initResourceModel(RipplesAddon.resLoc("wired_hook"), SimpleEntityModel::new, false);
        initTexture(RipplesAddon.resLoc("textures/entity/wired_hook.png"), false);
    }

    @Override
    public void render(WiredPotHookEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);
        Vec3 hookPos = entity.getPosition(partialTick);
        Vec3 anchorOffset = entity.getLarpedAnchor(partialTick).subtract(hookPos);
        WiredHookRenderer.renderRope(poseStack, buffer, anchorOffset, new Vec3(0, entity.getBbHeight() / 2, 0).add(entity.getViewVector(partialTick).scale(1 / 16.0)), entity.isHooked()? 0: 0.02F * (float) anchorOffset.length(), packedLight, 0.035F);

        if (entity.getOwner() instanceof LivingEntity owner) {
            Vec3 mouthOffset = WiredMouthLayer.getMouthPos(owner, partialTick).subtract(hookPos);
            Vec3 waterOffset = WiredUtil.getCauldronWaterCenter(entity.level(), entity.getPotPos()).subtract(hookPos);
            WiredHookRenderer.renderRope(poseStack, buffer, mouthOffset, waterOffset, 0.06F * (float) mouthOffset.distanceTo(waterOffset), packedLight, 0.035F);
        }
    }
}
