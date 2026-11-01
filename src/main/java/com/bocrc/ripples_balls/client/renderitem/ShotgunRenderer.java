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

public class ShotgunRenderer extends CustomItemRenderer {
    public static long shotTick = -1000;

    public ShotgunRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("shotgun"), RipplesAddon.resLoc("textures/item/shotgun.png"));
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

    private static final ActionAnimIdentifier SHOT_ANIM = ActionAnimIdentifier.getOrCreate("shot");
    private static final ActionAnimIdentifier RELOAD_ANIM = ActionAnimIdentifier.getOrCreate("reload");

    // todo: better animation handler
    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("shotgun"));
        AnimFramePose pose = anims != null ? currentPose(anims, itemStack) : null;
        if (pose == null) {
            super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
            return;
        }

        ModelPart shotgun = model.getModelRoot().getChild("shotgun");
        ModelPart pump = shotgun.getChild("pump");
        ModelPart hammer = shotgun.getChild("hammer");
        ModelPart shell = shotgun.getChild("shell");

        pose.getForModelPart("shotgun").apply(shotgun);
        pose.getForModelPart("pump").apply(pump);
        pose.getForModelPart("hammer").apply(hammer);
        pose.getForModelPart("shell").apply(shell);
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        shotgun.resetPose();
        pump.resetPose();
        hammer.resetPose();
        shell.resetPose();
    }

    private AnimFramePose currentPose(AnimationSet anims, ItemStack itemStack) {
        if (GunItem.isReloading(itemStack) && itemStack.getItem() instanceof GunItem gun) {
            RotpAnimDefinition anim = anims.getNamedAnim(RELOAD_ANIM);
            if (anim == null) return null;

            int ticksLeft = itemStack.getOrDefault(AddonItemComponents.GUN_RELOAD_TICKS, 0);
            float progress = 1 - Mth.clamp((ticksLeft - ClientUtil.partialTick()) / gun.getReloadTicks(), 0, 1);
            return anim.calcAnimPose(progress * anim.lengthInSeconds, 1, null, null);
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || itemStack != mc.player.getMainHandItem()) return null;

        RotpAnimDefinition anim = anims.getNamedAnim(SHOT_ANIM);
        if (anim == null) return null;

        float seconds = (mc.player.level().getGameTime() - shotTick + ClientUtil.partialTick()) / 20;
        return seconds < anim.lengthInSeconds ? anim.calcAnimPose(seconds, 1, null, null) : null;
    }
}
