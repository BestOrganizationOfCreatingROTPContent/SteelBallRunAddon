package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.AddonFirstPersonRender;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RingoClockRenderer extends CustomItemRenderer {
    public RingoClockRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("ringo"), RipplesAddon.resLoc("textures/item/ringo_layer.png"));
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
//        if (displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
//            poseStack.popPose();
//            renderFirstPersonArm(displayContext, poseStack, renderTypeBuffer, light);
//            poseStack.pushPose();
//            return;
//        }

        Minecraft mc = Minecraft.getInstance();
        BakedModel itemModel = mc.getItemRenderer().getModel(itemStack, mc.level, entity, 0);
        renderItemNormally(poseStack, itemStack, displayContext, renderTypeBuffer, light, overlay, itemModel);
    }
}