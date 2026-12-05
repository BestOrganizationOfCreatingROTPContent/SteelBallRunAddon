package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.github.standobyte.jojo.client.entityanim.IHumanoidAnimModel;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.mechanics.jojopose.RenderModelWithPose;
import com.github.standobyte.v1_21_4_stuff.renderstate.EntityRenderState;
import com.github.standobyte.v1_21_4_stuff.renderstate.HumanoidRenderState;
import com.github.standobyte.v1_21_4_stuff.renderstate.RenderStateCrutches;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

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
        ItemStack stack = t.getItemBySlot(EquipmentSlot.HEAD);
        MeatMaskComponent data = stack.get(AddonItemComponents.MEAT_MASK);
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher entityRendererManager = mc.getEntityRenderDispatcher();
        M parentModel = getParentModel();
        if (profile != null && !(t instanceof Player)) {
            renderPlayerDisguise(poseStack, buffer,
                    mc, t, profile,
                    limbSwing, limbSwingAmount,
                    packedLight, ageInTicks,
                    netHeadYaw, headPitch, parentModel);
        }
        if (data != null) {
            Optional<EntityType<?>> entityOp = EntityType.byString(data.getEntity().replace("entity.", "")
                    .replace(".", ":"));
            if (entityOp.isPresent()) {
                Entity newEntity = entityOp.get().create(mc.level);
                if (newEntity != null) {
                    EntityRenderer<Entity> renderer = (EntityRenderer<Entity>) entityRendererManager.getRenderer(newEntity);
                    if (renderer instanceof HumanoidMobRenderer<?, ?> humanoidMobRenderer) {
                        M humanModel = (M) humanoidMobRenderer.getModel();

                        HumanoidRenderState parentState = RenderStateCrutches.currentEntityRenderState;
                        RenderStateCrutches.beforeLivingRender(t, reusedState, humanoidMobRenderer,
                                Minecraft.getInstance().getEntityRenderDispatcher(), partialTicks);
                        if (humanModel instanceof IHumanoidAnimModel && RenderStateCrutches.currentEntityRenderState instanceof HumanoidRenderState) {
                            EntityRenderState.resetPose(humanModel);
                        }

                        humanModel.young = false;
                        humanModel.setupAnim((T) newEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                        parentModel.copyPropertiesTo(humanModel);

                        if (humanModel instanceof IHumanoidAnimModel humanoidModel && RenderStateCrutches.currentEntityRenderState instanceof HumanoidRenderState humanoidRS) {
                            humanoidModel.jojo_ripples$setupHumanoidAnim(humanoidRS);
                        }

                        if (FirstPersonRender.isRenderingFirstPersonAnim) {
                            humanModel.setAllVisible(false);
                            humanModel.leftArm.visible = parentModel.leftArm.visible;
                            humanModel.rightArm.visible = parentModel.rightArm.visible;
                            if (humanModel instanceof PlayerModel<?> playerModel) {
                                playerModel.leftSleeve.visible = parentModel.leftArm.visible;
                                playerModel.rightSleeve.visible = parentModel.rightArm.visible;
                            }
                        }

                        ResourceLocation texture = renderer.getTextureLocation(newEntity);
                        VertexConsumer vertex = buffer.getBuffer(RenderType.entityTranslucent(texture));
                        humanModel.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY);

                        if (FirstPersonRender.isRenderingFirstPersonAnim)
                            humanModel.setAllVisible(true);

                        if (humanModel instanceof IHumanoidAnimModel humanoidModel) {
                            humanoidModel.jojo_ripples$setupHumanoidPose(null);
                        }
                        RenderStateCrutches.currentEntityRenderState = parentState;
                    }
                }

            }

        }
    }

    public static void renderPlayerDisguise(PoseStack poseStack, MultiBufferSource buffer, Minecraft mc,
                                      LivingEntity entity, ResolvableProfile disguise, float limbSwing,
                                      float limbSwingAmount, int packedLight, float ageInTicks,
                                      float netHeadYaw, float headPitch, HumanoidModel parentModel ) {
        boolean slim = isSkinSlim(disguise.gameProfile());
        EntityModelSet modelSet = mc.getEntityModels();
        PlayerModel<LivingEntity> model = new PlayerModel<>(modelSet.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
        model.prepareMobModel(entity, limbSwing, limbSwingAmount, packedLight);
        model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        EntityRenderState.resetPose(model);
        parentModel.copyPropertiesTo((HumanoidModel<?>) model);
        model.rightPants.copyFrom(parentModel.rightLeg);
        model.leftPants.copyFrom(parentModel.leftLeg);
        model.rightSleeve.copyFrom(parentModel.rightArm);
        model.leftSleeve.copyFrom(parentModel.leftArm);
        model.jacket.copyFrom(parentModel.body);
        model.hat.copyFrom(parentModel.head);
        model.rightArm.copyFrom(parentModel.rightArm);
        model.leftArm.copyFrom(parentModel.leftArm);
        VertexConsumer ivertexbuilder = buffer.getBuffer(RenderType.entityCutoutNoCull(mc.getSkinManager().getInsecureSkin(disguise.gameProfile()).texture()));
        model.renderToBuffer(poseStack, ivertexbuilder, packedLight, OverlayTexture.NO_OVERLAY);
    }

    public static boolean renderMobInGui(LivingEntity entity, HumanoidModel<?> posedModel, @Nullable HumanoidRenderState renderState, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        MeatMaskComponent data = entity.getItemBySlot(EquipmentSlot.HEAD).get(AddonItemComponents.MEAT_MASK);
        if (data == null) return false;
        Optional<EntityType<?>> type = EntityType.byString(data.getEntity().replace("entity.", "").replace(".", ":"));
        if (type.isEmpty()) return false;
        Entity mob = type.get().create(entity.level());
        if (mob == null || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob) instanceof HumanoidMobRenderer<?, ?> renderer)) return false;

        HumanoidModel mobModel = renderer.getModel();
        mobModel.young = false;
        if (renderState != null && mobModel instanceof IHumanoidAnimModel) {
            RenderModelWithPose.apply(renderState, mobModel);
        } else
            posedModel.copyPropertiesTo(mobModel);

        mobModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(((EntityRenderer<Entity>) (EntityRenderer<?>) renderer).getTextureLocation(mob))), packedLight, OverlayTexture.NO_OVERLAY);
        if (mobModel instanceof IHumanoidAnimModel animModel) {
            animModel.jojo_ripples$setupHumanoidPose(null);
        }
        return true;
    }

    public static boolean isSkinSlim(GameProfile profile) {
        SkinManager skinManager = Minecraft.getInstance().getSkinManager();
        return skinManager.getInsecureSkin(profile).model().id().equals("slim");
    }
}
