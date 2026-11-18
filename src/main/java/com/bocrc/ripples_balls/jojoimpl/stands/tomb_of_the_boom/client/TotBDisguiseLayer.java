package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class TotBDisguiseLayer <T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    public TotBDisguiseLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        UUID disguiseId = entity.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE_UUID);
        if (!disguiseId.toString().equals("681a5650-b715-4b39-b1b5-86b399dbba69")) {
            AbstractClientPlayer disguise = (AbstractClientPlayer) entity.level().getPlayerByUUID(disguiseId);
            disguise.getSkin();
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {

    }
}
