package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.IllusionEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class IllusionRenderer extends SimpleEntityRenderer<IllusionEntity, EntityModel<IllusionEntity>> {
    public IllusionRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public void render(IllusionEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
//        if (entity.getOriginal() == null) return;
//        Entity owner = entity.getOriginal();
//        Vec3 offset = entity.offsetFromOriginal;
//        float yRot = Mth.lerp(partialTick, owner.yRotO, owner.getYRot());
//        Minecraft.getInstance().getEntityRenderDispatcher().render(
//                entity.getOriginal(),
//                offset.x(), offset.y(), offset.z(), yRot, partialTick, poseStack, buffer, packedLight);
    }
}
