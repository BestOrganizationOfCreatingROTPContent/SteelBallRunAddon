package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesPiece;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.animal.Pig;

public class PigClothesLayer extends RenderLayer<Pig, PigModel<Pig>> {
    public PigClothesLayer(RenderLayerParent<Pig, PigModel<Pig>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pig pig, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (pig.isInvisible() || pig.isBaby() || !pig.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) return;
        HorseClothesInventory clothes = pig.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        PigModel<Pig> parent = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(pig, 0);

        for (int slot = 0; slot < clothes.getSlots(); slot++) {
            ClothesPiece piece = HorseClothesLayer.getPiece(clothes.getStackInSlot(slot));
            if (piece == null) continue;
            ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(piece.modelId.location()).getModelRoot();
            if (root == null) continue;

            VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(piece.textureActualPath));
            switch (HorseClothesInventory.SLOTS.get(slot)) {
                case HEAD -> HorseClothesLayer.renderPart(root, "head", parent.head, poseStack, vertices, packedLight, overlay);
                case CHEST -> {
                    if (root.hasChild("body") && root.getChild("body").hasChild("saddle")) {
                        root.getChild("body").getChild("saddle").visible = pig.isSaddled();
                    }
                    HorseClothesLayer.renderPart(root, "body", parent.body, poseStack, vertices, packedLight, overlay);
                }
                case LEGS -> {
                    HorseClothesLayer.renderPart(root, "left_front_leg", parent.leftFrontLeg, poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "right_front_leg", parent.rightFrontLeg, poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "left_hind_leg", parent.leftHindLeg, poseStack, vertices, packedLight, overlay);
                    HorseClothesLayer.renderPart(root, "right_hind_leg", parent.rightHindLeg, poseStack, vertices, packedLight, overlay);
                }
                default -> {}
            }
        }
    }
}
