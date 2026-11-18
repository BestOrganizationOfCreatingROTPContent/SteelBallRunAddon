package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.github.standobyte.jojo.client.entityanim.IHumanoidAnimModel;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.config.internal.packets.RemoteCommonConfigPacket;
import com.github.standobyte.jojo.powersystem.entityaction.ActionComboStringTracker;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.netcode.SyncType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.renderstate.EntityRenderState;
import com.github.standobyte.v1_21_4_stuff.renderstate.HumanoidRenderState;
import com.github.standobyte.v1_21_4_stuff.renderstate.RenderStateCrutches;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.PlayerHeadBlock;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public class DisguiseLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private static HumanoidRenderState reusedState = new HumanoidRenderState();

    public DisguiseLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {

    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (t.isInvisible()) {
            return;
        }
        GameProfile hkprofile = new GameProfile(UUID.fromString("6c507332-efe6-4d74-a099-21f3f1143550"), "HK47bot");
        ItemStack stack = t.getItemBySlot(EquipmentSlot.HEAD);
        MeatMaskComponent data = stack.get(AddonItemComponents.MEAT_MASK);
        ResolvableProfile profile = new ResolvableProfile(hkprofile)/*stack.get(DataComponents.PROFILE)*/;
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher entityRendererManager = mc.getEntityRenderDispatcher();
        M parentModel = getParentModel();

        if (profile != null) {
            boolean slim = isSkinSlim(profile.gameProfile());
            System.out.println(slim);
            EntityModelSet modelSet = mc.getEntityModels();
            PlayerModel<LivingEntity> model = new PlayerModel<>(modelSet.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
            model.prepareMobModel(t, limbSwing, limbSwingAmount, packedLight);
            model.setupAnim(t, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            EntityRenderState.resetPose(model);
            parentModel.copyPropertiesTo((HumanoidModel<T>) model);
            model.rightPants.copyFrom(parentModel.rightLeg);
            model.leftPants.copyFrom(parentModel.leftLeg);
            model.rightSleeve.copyFrom(parentModel.rightArm);
            model.leftSleeve.copyFrom(parentModel.leftArm);
            model.jacket.copyFrom(parentModel.body);
            model.hat.copyFrom(parentModel.head);
            model.rightArm.copyFrom(parentModel.rightArm);
            model.leftArm.copyFrom(parentModel.leftArm);
            VertexConsumer ivertexbuilder = buffer.getBuffer(RenderType.entityCutoutNoCull(mc.getSkinManager().getInsecureSkin(profile.gameProfile()).texture()));
            model.renderToBuffer(poseStack, ivertexbuilder, packedLight, OverlayTexture.NO_OVERLAY);
        }
        if (data != null) {
            Optional<EntityType<?>> entityOp = EntityType.byString(data.getEntity().replace("entity.", "")
                    .replace(".", ":"));
            if (entityOp.isPresent()) {
                Entity newEntity = entityOp.get().create(mc.level);
                if (newEntity != null) {
                    EntityRenderer<Entity> renderer = (EntityRenderer<Entity>) entityRendererManager.getRenderer(newEntity);
                    if (renderer instanceof HumanoidMobRenderer<?, ?> humanoidMobRenderer) {
                        LivingEntity livingEntity = (LivingEntity) newEntity;
                        M humanModel = (M) humanoidMobRenderer.getModel();

                        RenderStateCrutches.beforeLivingRender(t, reusedState, humanoidMobRenderer,
                                Minecraft.getInstance().getEntityRenderDispatcher(), partialTicks);
                        if (humanModel instanceof IHumanoidAnimModel && RenderStateCrutches.currentEntityRenderState instanceof HumanoidRenderState) {
                            EntityRenderState.resetPose(humanModel);
                        }

                        AnimationUtils.animateZombieArms(parentModel.leftArm, parentModel.rightArm, true, livingEntity.attackAnim, ageInTicks);
                        humanModel.young = false;
                        humanModel.setupAnim((T) newEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

                        if (humanModel instanceof IHumanoidAnimModel humanoidModel && RenderStateCrutches.currentEntityRenderState instanceof HumanoidRenderState humanoidRS) {
                            humanoidModel.jojo_ripples$setupHumanoidAnim(humanoidRS);
                        }

                        ResourceLocation texture = renderer.getTextureLocation(newEntity);
                        VertexConsumer vertex = buffer.getBuffer(RenderType.entityTranslucent(texture));
                        humanModel.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY);
                    }
                }

            }

        }
    }

    public static boolean isSkinSlim(GameProfile profile) {
        return DefaultPlayerSkin.get(profile).model().id().equals("slim");
    }

    private static final JsonParser PARSER = new JsonParser();

    public boolean isSlimSkin(GameProfile profile) {
        Property textures = profile.getProperties().get("textures").stream().findFirst().orElse(null);
        if (textures == null) {
            return DefaultPlayerSkin.get(profile.getId()).texture().toString().contains("slim");
        }
        try {
            String json = new String(Base64.getDecoder().decode(textures.value()));
            JsonObject jsonObject = PARSER.parse(json).getAsJsonObject();
            RipplesAddon.getLogger().debug("Not Default fail {}", jsonObject);

            if (jsonObject.has("textures")) {
                JsonObject texturesObj = jsonObject.getAsJsonObject("textures");
                if (texturesObj.has("SKIN")) {
                    JsonObject skin = texturesObj.getAsJsonObject("SKIN");
                    if (skin.has("metadata")) {
                        JsonObject metadata = skin.getAsJsonObject("metadata");
                        if (metadata.has("model")) {
                            return metadata.get("model").getAsString().equals("slim");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
