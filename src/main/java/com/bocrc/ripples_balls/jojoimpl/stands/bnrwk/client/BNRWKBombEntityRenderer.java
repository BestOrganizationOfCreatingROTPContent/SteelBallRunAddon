package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client;

import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public class BNRWKBombEntityRenderer extends SimpleEntityRenderer<BNRWKBombEntity, EntityModel<BNRWKBombEntity>> {
    public BNRWKBombEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }
    @Override
    public void render(BNRWKBombEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Vec3 pos = entity.getPosition(partialTick);
        Minecraft mc = Minecraft.getInstance();
//        Particle particle = mc.particleEngine.createParticle(AddonParticles.BNRWK_BOMB.get(), pos.x(), pos.y()+(entity.getBbHeight()*0.5F), pos.z(), 0, 0, 0);

//        entity.level().addParticle(AddonParticles.BNRWK_BOMB.get(), pos.x(), pos.y()+(entity.getBbHeight()*0.5F), pos.z(), 0, 0, 0);
    }
}
