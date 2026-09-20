package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class WormholeEntityRenderer extends SimpleEntityRenderer<WormholeEntity, SimpleEntityModel<WormholeEntity>> {
    public WormholeEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public void render(WormholeEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        RotpAnimDefinition animation = getStandSkin(entity)
                .getAnimation(RipplesAddon.resLoc("wormhole"), ActionAnimIdentifier.getOrCreate("idle"));

        if (animation != null) {
            float seconds = animation.getAnimTime(entity.tickCount + partialTick);
            AnimFramePose framePose = animation.calcAnimPose(seconds, 1, null, null);
            RotpAnimDefinition.animate(getEntityModel(entity), framePose);
        }

        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);
    }
}
