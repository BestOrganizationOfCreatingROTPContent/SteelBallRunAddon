package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.ResourceModelEntry;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class TuskNailsLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private final ResourceModelEntry nailsModel;

    public TuskNailsLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        this.nailsModel = RotpGeckoModelLoader.getInstance().getModelContainer(RipplesAddon.resLoc("tusk_nails"));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        StandPower stand = StandPower.get(entity);
        if (stand != null && stand.getPowerType() instanceof TuskPowerType && stand.isSummoned()) {
            for (HumanoidArm side : HumanoidArm.values()) {
                if (!FirstPersonModelLayer.getArm(getParentModel(), side).visible) continue;
                poseStack.pushPose();
                getParentModel().translateToHand(side, poseStack);
                renderHand(nailsModel, poseStack, buffer, entity, stand, side, ageInTicks, packedLight, 0xFFFFFFFF);
                poseStack.popPose();
            }
        }
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light,
                                      LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {
        if (entity.isInvisible()) return;
        StandPower stand = StandPower.get(entity);
        ModelPart arm = FirstPersonModelLayer.getArm(getParentModel(), side);
        if (stand != null && stand.getPowerType() instanceof TuskPowerType && stand.isSummoned() && arm.visible) {
            poseStack.pushPose();
            arm.translateAndRotate(poseStack);
            if (ModelUtil.isSlimModel(entity)) {
                poseStack.translate((side == HumanoidArm.RIGHT ? 0.5F : -0.5F) / 16, 0, 0);
            }
            renderHand(nailsModel, poseStack, buffer, entity, stand, side, entity.tickCount + partialTick, light, 0xFFFFFFFF);
            poseStack.popPose();
        }
    }

    static void renderHand(ResourceModelEntry nailsModel, PoseStack poseStack, MultiBufferSource buffer, LivingEntity entity, StandPower stand, HumanoidArm side, float ticks, int light, int color) {
        StandSkin skin = StandSkinsLoader.getInstance().getSkin(stand);
        SimpleEntityModel<?> model = nailsModel.getModel(skin);
        if (model == null) return;

        String sideName = side == HumanoidArm.RIGHT ? "right" : "left";
        ModelPart hand = model.root().getChild(sideName + "_nails");
        NailData nailData = entity.getData(AddonDataAttachmentTypes.NAILS.get());
        NailData.Nail[] nails = nailData.getNails();
        int firstNail = side == entity.getMainArm() ? 0 : 5;
        for (int i = 0; i < 5; i++) {
            NailData.Nail nail = nails[firstNail + i];
            ModelPart nailPart = hand.getChild(sideName + "_nail" + (i + 1));
            nailPart.visible = nail.nailIsPresent() && !nail.isGoldenRectangle();
            nailPart.yRot = (side == HumanoidArm.RIGHT ? 1 : -1) * nail.getRotationDegrees(ticks % 1) * Mth.DEG_TO_RAD;
        }
        ResourceLocation texture = skin.getTexture(RipplesAddon.resLoc("textures/entity/finger_nails.png"));
        RenderType renderType = FastColor.ARGB32.alpha(color) == 255 ? RenderType.entityCutoutNoCull(texture) : RenderType.entityTranslucent(texture);
        hand.render(poseStack, buffer.getBuffer(renderType), light, OverlayTexture.NO_OVERLAY, color);

        ResourceLocation goldenTexture = skin.getTexture(RipplesAddon.resLoc("textures/entity/finger_nails_golden.png"));
        RenderType goldenType = FastColor.ARGB32.alpha(color) == 255 ? RenderType.entityCutoutNoCull(goldenTexture) : RenderType.entityTranslucent(goldenTexture);
        for (int i = 0; i < 5; i++) {
            NailData.Nail nail = nails[firstNail + i];
            if (!nail.nailIsPresent() || !nail.isGoldenRectangle()) continue;
            ModelPart nailPart = hand.getChild(sideName + "_nail" + (i + 1));
            hand.getAllParts().forEach(part -> part.visible = part == hand || part == nailPart);
            hand.render(poseStack, buffer.getBuffer(goldenType), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
        }
    }
}
