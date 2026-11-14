package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WreckingBallRenderer extends SteelBallRenderer {
    public static boolean _hideSatellites = false;

    public WreckingBallRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("wrecking_ball_no_visuals"), RipplesAddon.resLoc("wrecking_ball_visuals"), RipplesAddon.resLoc("textures/item/wrecking_ball.png"));
    }

    @Override
    protected void doRenderWithColor(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack,
                                     MultiBufferSource renderTypeBuffer, int light, int overlay, int color) {
        if (model.getModelRoot() != null) {
            model.getModelRoot().getChild("group").getChild("satellites").visible = !_hideSatellites;
        }
        super.doRenderWithColor(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay, color);
    }
}
