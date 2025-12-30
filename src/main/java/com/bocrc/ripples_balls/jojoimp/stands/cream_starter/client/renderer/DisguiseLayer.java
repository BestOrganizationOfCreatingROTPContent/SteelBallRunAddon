package com.bocrc.ripples_balls.jojoimp.stands.cream_starter.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.MeatMaskComponent;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.v1_21_4_stuff.renderstate.EntityRenderState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.Base64;
import java.util.Optional;

public class DisguiseLayer <T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    public DisguiseLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer) {

    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack =t.getItemBySlot(EquipmentSlot.HEAD);
        MeatMaskComponent data = stack.get(SteelComponents.MEAT_MASK);
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher entityRendererManager = mc.getEntityRenderDispatcher();
        poseStack.pushPose();
        M parentModel = getParentModel();
        if(profile != null){
            HumanoidModel<LivingEntity> model =  new PlayerModel<>(getParentModel().hat,isSlimSkin(profile.gameProfile()));
            parentModel.copyPropertiesTo((HumanoidModel<T>) model);
            model.prepareMobModel(t,limbSwing,limbSwingAmount,packedLight);
            model.setupAnim(t,limbSwing,limbSwingAmount,ageInTicks,netHeadYaw,headPitch);
            EntityRenderState.resetPose(model);
            VertexConsumer ivertexbuilder = buffer.getBuffer(RenderType.entityCutoutNoCull(mc.getSkinManager().getInsecureSkin(profile.gameProfile()).texture()));
            model.renderToBuffer(poseStack,ivertexbuilder,packedLight, OverlayTexture.NO_OVERLAY);
        }else if(data != null){
            Optional<EntityType<?>> entityOp = EntityType.byString(data.getEntity().replace("entity.","")
                    .replace(".",":"));
            if(entityOp.isPresent()){
                RipplesAddon.getLogger().debug("Sex");

                Entity newEntity = entityOp.get().create(mc.level);
                EntityRenderer<Entity> renderer = (EntityRenderer<Entity>) entityRendererManager.getRenderer(newEntity);
                if(renderer instanceof HumanoidMobRenderer<?,?> humanoidMobRenderer){



                    M humanModel = (M) humanoidMobRenderer.getModel();
                    humanModel.young = false;
                    humanModel.setupAnim((T) newEntity,limbSwing,limbSwingAmount,ageInTicks,netHeadYaw,headPitch);
                    ResourceLocation texture =renderer.getTextureLocation(newEntity);
                    VertexConsumer vertex = buffer.getBuffer(RenderType.entityTranslucent(texture));
                    humanModel.renderToBuffer(poseStack,vertex,packedLight,OverlayTexture.NO_OVERLAY);
                }
            }

        }

    }


    private static final JsonParser PARSER = new JsonParser();
    public boolean isSlimSkin(GameProfile profile) {
        Property textures = profile.getProperties().get("textures").stream().findFirst().orElse(null);
        if (textures == null) {
            return DefaultPlayerSkin.get(profile.getId()).equals("slim");
        }
        try {
            String json = new String(Base64.getDecoder().decode(textures.value()));
            JsonObject jsonObject = PARSER.parse(json).getAsJsonObject();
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
