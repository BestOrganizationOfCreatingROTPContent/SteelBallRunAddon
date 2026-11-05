package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesPiece;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.animal.camel.Camel;

public class CamelClothesLayer extends RenderLayer<Camel, CamelModel<Camel>> {
    public CamelClothesLayer(RenderLayerParent<Camel, CamelModel<Camel>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Camel camel, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (camel.isInvisible() || camel.isBaby() || !camel.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) return;
        HorseClothesInventory clothes = camel.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        ModelPart parent = getParentModel().root();
        ModelPart parentBody = parent.getChild("body");
        int overlay = LivingEntityRenderer.getOverlayCoords(camel, 0);

        for (int slot = 0; slot < clothes.getSlots(); slot++) {
            ClothesPiece piece = HorseClothesLayer.getPiece(clothes.getStackInSlot(slot));
            if (piece == null) continue;
            ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(piece.modelId.location()).getModelRoot();
            if (root == null) continue;

            VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(piece.textureActualPath));
            switch (HorseClothesInventory.SLOTS.get(slot)) {
                case HEAD -> {
                    poseStack.pushPose();
                    parentBody.translateAndRotate(poseStack);
                    HorseClothesLayer.renderPart(root, "head", parentBody.getChild("head"), poseStack, vertices, packedLight, overlay);
                    poseStack.popPose();
                }
                case CHEST -> {
                    if (root.hasChild("body") && root.getChild("body").hasChild("saddle")) {
                        root.getChild("body").getChild("saddle").visible = camel.isSaddled();
                    }
                    HorseClothesLayer.renderPart(root, "body", parentBody, poseStack, vertices, packedLight, overlay);
                }
                case LEGS -> {
                    HorseClothesLayer.renderPart(root, "left_front_leg", parent.getChild("left_front_leg"), poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "right_front_leg", parent.getChild("right_front_leg"), poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "left_hind_leg", parent.getChild("left_hind_leg"), poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "right_hind_leg", parent.getChild("right_hind_leg"), poseStack, vertices, packedLight, overlay);
                }
                default -> {}
            }
        }
    }
}
