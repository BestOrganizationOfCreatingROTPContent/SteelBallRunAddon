package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityanim.IHumanoidAnimModel;
import com.github.standobyte.jojo.client.entityanim.player.PlayerAnimRigLoad;
import com.github.standobyte.jojo.client.entityrender.ModelPartWithName;
import com.github.standobyte.jojo.client.entityrender.ModelWithExtraFeatures;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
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

public class BracerLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private final ResourceLocation TEXTURE_ID = ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID, "textures/stand/chocolate_disco_bracer.png");
    private final ResourceLocation MODEL_ID = RipplesAddon.resLoc("chocolate_disco_bracer");

    public BracerLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T t, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ClientGlobals.canSeeStands || (t.isInvisible() && !(t instanceof MannequinEntity))) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (t == mc.player && mc.options.getCameraType().isFirstPerson() && !FirstPersonRender.isRenderingFirstPersonAnim) {
            return;
        }
        HumanoidArm arm = t.getMainArm().getOpposite();
        if (!(arm == HumanoidArm.LEFT ? getParentModel().leftArm : getParentModel().rightArm).visible) return;

        StandPower power = StandPower.get(t);
        if (power != null && power.getPowerType() == AddonStands.CHOCOLATE_DISCO.get() && power.isSummoned()) {
            renderChocolateDisco(poseStack, buffer, packedLight, power, t, partialTicks, ageInTicks, netHeadYaw, headPitch, false, 1);
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {
        if (!ClientGlobals.canSeeStands || humanoidArm != entity.getMainArm().getOpposite()) return;
        StandPower power = StandPower.get(entity);
        if (power != null && power.getPowerType() == AddonStands.CHOCOLATE_DISCO.get() && power.isSummoned()) {
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            float ageInTicks = entity.tickCount + partialTicks;
            renderChocolateDisco(poseStack, buffer, packedLight, power, entity, partialTicks, ageInTicks, 0, 0, true, 1);
        }
    }

    private void renderChocolateDisco(PoseStack poseStack, MultiBufferSource buffer, int packedLight, StandPower power, LivingEntity entity, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, boolean firstPerson, float alpha) {
        StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
        if (skin == null) throw new NullPointerException("Chocolate Disco's skin is null");
        ResourceLocation texture = skin.getTexture(TEXTURE_ID);
        LayerDefinition layerDef = skin.getModelDef(MODEL_ID);
        if (layerDef == null) return;

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        if (model.root().hasChild("Player")) {
            model.root().getChild("Player").visible = false;
        }

        if (model.root().hasChild("chocoLeft")) {
            model.root().getChild("chocoLeft").setPos(0, 0, 0);
        }

        poseStack.pushPose();
        translateToArm(poseStack, entity.getMainArm().getOpposite(), firstPerson);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        int color = ARGB.white(alpha);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }

    private void translateToArm(PoseStack poseStack, HumanoidArm arm, boolean firstPerson) {
        M parentModel = getParentModel();
        if (!firstPerson && ((IHumanoidAnimModel) parentModel).jojo_rippes$isPlayingAnimation()) {
            String armName = arm == HumanoidArm.LEFT ? "left_arm" : "right_arm";
            for (ModelPartWithName part : ((ModelWithExtraFeatures) PlayerAnimRigLoad.getModel()).jojo_ripples$getPathToModelPart(armName)) {
                part.part().translateAndRotate(poseStack);
            }
        } else {
            (arm == HumanoidArm.LEFT ? parentModel.leftArm : parentModel.rightArm).translateAndRotate(poseStack);
        }
        if (arm == HumanoidArm.RIGHT) {
            poseStack.scale(-1, 1, 1);
        }
    }
}