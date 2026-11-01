package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RevolverRenderer extends CustomItemRenderer {
    public RevolverRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("revolver"), RipplesAddon.resLoc("textures/item/revolver.png"));
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        switch (displayContext) {
            case GUI, GROUND, FIXED -> {
                renderItemNormally(poseStack, itemStack, displayContext, renderTypeBuffer, light, overlay,
                    Minecraft.getInstance().getItemRenderer().getModel(itemStack, null, null, 0));
            }
            default -> super.renderByItem(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
        }
    }

    private static final ActionAnimIdentifier RELOAD_ANIM = ActionAnimIdentifier.getOrCreate("reload");

    // todo: better animation handler
    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("revolver"));
        RotpAnimDefinition anim = anims != null ? anims.getNamedAnim(RELOAD_ANIM) : null;
        if (anim == null || !GunItem.isReloading(itemStack) || !(itemStack.getItem() instanceof GunItem gun)) {
            super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
            return;
        }

        ModelPart revolver = model.getModelRoot().getChild("revolver");
        ModelPart cylinder = revolver.getChild("cylinder");
        ModelPart hammer = revolver.getChild("hammer");

        int ticksLeft = itemStack.getOrDefault(AddonItemComponents.GUN_RELOAD_TICKS, 0);
        float progress = 1 - Mth.clamp((ticksLeft - ClientUtil.partialTick()) / gun.getReloadTicks(), 0, 1);
        AnimFramePose pose = anim.calcAnimPose(progress * anim.lengthInSeconds, 1, null, null);
        pose.getForModelPart("revolver").apply(revolver);
        pose.getForModelPart("cylinder").apply(cylinder);
        pose.getForModelPart("hammer").apply(hammer);
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        revolver.resetPose();
        cylinder.resetPose();
        hammer.resetPose();
    }
}
