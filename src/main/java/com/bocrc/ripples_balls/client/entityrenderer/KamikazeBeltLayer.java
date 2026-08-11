package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.item.KamikazeBeltItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class KamikazeBeltLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    protected static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/item/layer/kamikaze_belt.png");
    protected final EntityModel<T> layerModel;

    public KamikazeBeltLayer(RenderLayerParent<T, M> renderer, EntityModel<T> layerModel) {
        super(renderer);
        this.layerModel = layerModel;
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight,
                       @NotNull T t, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(t.getItemBySlot(t.getEquipmentSlotForItem(AddonItems.KAMIKAZE_BELT.toStack())).getItem() instanceof KamikazeBeltItem))
            return;

        M model = getParentModel();
        model.copyPropertiesTo(layerModel);

        VertexConsumer vertex = buffer.getBuffer(RenderType.armorCutoutNoCull(TEXTURE));

        poseStack.pushPose();
        float scale = 0.9f;
        poseStack.scale(scale, scale, scale);

        layerModel.renderToBuffer(poseStack, vertex, packedLight, LivingEntityRenderer.getOverlayCoords(t, 0f));
        poseStack.popPose();
    }
}
