package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.network.toServer.TotBDisguiseNicknamePacket;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.v1_21_4_stuff.renderstate.EntityRenderState;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;
import java.util.UUID;

import static com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer.isSkinSlim;
import static com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer.renderPlayerDisguise;

public class TotBDisguiseLayer <T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    public TotBDisguiseLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        UUID disguiseId = getDisguiseId(entity);
        M parentModel = getParentModel();
        if (shouldRenderTotBDisguise(disguiseId, entity)) {
            ResolvableProfile disguise = getDisguise(entity);
            Minecraft mc = Minecraft.getInstance();
            renderPlayerDisguise(poseStack, buffer,
                    mc, entity, disguise,
                    limbSwing, limbSwingAmount,
                    packedLight, ageInTicks,
                    netHeadYaw, headPitch, parentModel);
        }
    }

    public static boolean shouldRenderTotBDisguise(UUID disguiseId, LivingEntity entity) {
        return !disguiseId.toString().equals("681a5650-b715-4b39-b1b5-86b399dbba69") && !disguiseId.equals(entity.getUUID());
    }

    public static UUID getDisguiseId(Entity entity) {
        return entity.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE_UUID);
    }

    public static ResolvableProfile getDisguise(Entity entity) {
        return new ResolvableProfile(Optional.empty(), Optional.of(getDisguiseId(entity)), new PropertyMap());
    }

    public static void setDisguise(String disguiseName) {
        PacketDistributor.sendToServer(new TotBDisguiseNicknamePacket(disguiseName));
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {

    }
}
