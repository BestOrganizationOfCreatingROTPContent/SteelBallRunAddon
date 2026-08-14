package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class RingoLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private static final ResourceLocation RINGO_TEXTURE = ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID, "textures/item/ringo_layer.png");
    private static final ResourceLocation MODEL_ID = RipplesAddon.resLoc("ringo");

    public RingoLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!hasRingoClock(entity)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        renderRingo(poseStack, buffer, packedLight, entity, getParentModel(), null);
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity, LivingEntityRenderer<?, ?> livingEntityRenderer, float partialTick) {
        if (!hasRingoClock(entity, humanoidArm)) {
            return;
        }

        renderRingoFirstPerson(poseStack, buffer, packedLight, humanoidArm);
    }

    private void renderRingo(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity, HumanoidModel<?> sourceModel, HumanoidArm onlyArm) {
        RotpGeckoModelLoader modelLoader = RotpGeckoModelLoader.getInstance();
        if (modelLoader == null) {
            return;
        }

        LayerDefinition layerDef = modelLoader.getModelDefinition(MODEL_ID);
        if (layerDef == null) {
            return;
        }

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        syncArmTransforms(model.root(), sourceModel);
        setArmVisibility(model.root(), entity, onlyArm);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(RINGO_TEXTURE));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void renderRingoFirstPerson(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanoidArm arm) {
        RotpGeckoModelLoader modelLoader = RotpGeckoModelLoader.getInstance();
        if (modelLoader == null) {
            return;
        }

        LayerDefinition layerDef = modelLoader.getModelDefinition(MODEL_ID);
        if (layerDef == null) {
            return;
        }

        SimpleEntityModel<LivingEntity> model = new SimpleEntityModel<>(layerDef.bakeRoot());
        ((Model_1_21_2plus) model).jojo_ripples$initRoot(model.root());

        ModelPart armPart = getArmPart(model.root(), arm);
        if (armPart == null) {
            return;
        }

        armPart.visible = true;
        armPart.xRot = 0.0F;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(RINGO_TEXTURE));
        armPart.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void syncArmTransforms(ModelPart root, HumanoidModel<?> sourceModel) {
        if (sourceModel == null) {
            return;
        }

        if (root.hasChild("leftArm")) {
            root.getChild("leftArm").copyFrom(sourceModel.leftArm);
        }
        if (root.hasChild("rightArm")) {
            root.getChild("rightArm").copyFrom(sourceModel.rightArm);
        }
    }

    private ModelPart getArmPart(ModelPart root, HumanoidArm arm) {
        String armName = arm == HumanoidArm.LEFT ? "leftArm" : "rightArm";
        return root.hasChild(armName) ? root.getChild(armName) : null;
    }

    private void setArmVisibility(ModelPart root, LivingEntity entity, HumanoidArm onlyArm) {
        boolean showLeftArm = hasRingoClock(entity, HumanoidArm.LEFT);
        boolean showRightArm = hasRingoClock(entity, HumanoidArm.RIGHT);

        if (onlyArm != null) {
            showLeftArm &= onlyArm == HumanoidArm.LEFT;
            showRightArm &= onlyArm == HumanoidArm.RIGHT;
        }

        if (root.hasChild("leftArm")) {
            root.getChild("leftArm").visible = showLeftArm;
        }
        if (root.hasChild("rightArm")) {
            root.getChild("rightArm").visible = showRightArm;
        }
    }

    private boolean hasRingoClock(LivingEntity entity) {
        return hasRingoClock(entity, HumanoidArm.LEFT) || hasRingoClock(entity, HumanoidArm.RIGHT);
    }

    private boolean hasRingoClock(LivingEntity entity, HumanoidArm arm) {
        InteractionHand hand = entity.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return entity.getItemInHand(hand).is(AddonItems.RINGOS_WATCH.get());
    }
}
