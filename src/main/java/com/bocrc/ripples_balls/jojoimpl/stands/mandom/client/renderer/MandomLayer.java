package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderState;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class MandomLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private final ResourceLocation MANDOM = ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID, "textures/entity/mandom.png");
    private final ResourceLocation MODEL_ID = RipplesAddon.resLoc("mandom");

    private static final ActionAnimIdentifier IDLE_CROUCH_ANIM = ActionAnimIdentifier.getOrCreate("idle_crouch", true);

    public MandomLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible() && !(t instanceof MannequinEntity))) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (t == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        StandPower power = StandPower.get(t);
        if (power != null && power.getPowerType() == AddonStands.MANDOM.get() && power.isSummoned()) {
            renderMandom(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, netHeadYaw, headPitch, false);
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity t, LivingEntityRenderer<?, ?> livingEntityRenderer) {
        if (!ClientGlobals.canSeeStands) return;

        StandPower power = StandPower.get(t);
        if (power != null && power.getPowerType() == AddonStands.MANDOM.get() && power.isSummoned()) {
            float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            float ageInTicks = t.tickCount + partialTick;

            poseStack.pushPose();

            if (humanoidArm == HumanoidArm.RIGHT) {
                poseStack.translate(0.3D, -0.4D, -0.6D);
            } else {
                poseStack.translate(-0.3D, -0.4D, -0.6D);
            }

            renderMandom(poseStack, buffer, packedLight, power, t, partialTick, ageInTicks, 0, 0, true);

            poseStack.popPose();
        }
    }

    private void renderMandom(PoseStack poseStack, MultiBufferSource buffer, int packedLight, StandPower power, LivingEntity entity, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, boolean firstPerson) {
        StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
        if (skin == null) throw new NullPointerException("Mandom's skin is null");
        ResourceLocation texture = skin.getTexture(MANDOM);

        LayerDefinition layerDef = skin.getModelDef(MODEL_ID);
        if (layerDef == null) return;

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        if (model.root().hasChild("Player")) {
            model.root().getChild("Player").visible = false;
        }

        if (skin != null) {
            ActionAnimIdentifier animToPlay = (!firstPerson && entity.isCrouching())
                    ? IDLE_CROUCH_ANIM
                    : StandEntityRenderer.IDLE_ANIM;

            RotpAnimDefinition anim = skin.getAnimation(MODEL_ID, anims -> {
                if (anims == null) {
                    return null;
                }

                RotpAnimDefinition selectedAnim = anims.getNamedAnim(animToPlay);
                return selectedAnim != null ? selectedAnim : anims.getNamedAnim(StandEntityRenderer.IDLE_ANIM);
            });

            if (anim != null) {
                StandEntityRenderState renderState = new StandEntityRenderState();
                renderState.yRot = netHeadYaw;
                renderState.xRot = headPitch;
                renderState.ageInTicks = ageInTicks;

                float animTime = anim.getAnimTime(ageInTicks);
                anim.animate(model, renderState, animTime, 1.0F);
            }
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
    }
}