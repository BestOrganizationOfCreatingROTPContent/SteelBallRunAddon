package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim.GunPlayerAnimDefinition;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ShotgunRenderer extends CustomItemRenderer {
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

    // todo: better animation handler
    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("shotgun"));
        if (anims == null || !(itemStack.getItem() instanceof GunItem gun)) {
            super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
            return;
        }

        ModelPart shotgun = model.getModelRoot().getChild("shotgun");
        ModelPart barrels = shotgun.getChild("barrels");
        boolean leftHand = GunPlayerAnimDefinition.isLeftHand(displayContext);
        String firstSide = leftHand ? "_l" : "_r";
        String secondSide = leftHand ? "_r" : "_l";
        ModelPart shellFirst = barrels.getChild("shell" + firstSide);
        ModelPart shellSecond = barrels.getChild("shell" + secondSide);
        ModelPart hammerFirst = shotgun.getChild("hammer" + firstSide);
        ModelPart hammerSecond = shotgun.getChild("hammer" + secondSide);

        int ammo = gun.getAmmo(itemStack);
        AnimFramePose pose = currentPose(anims, itemStack, displayContext);
        if (pose != null) {
            pose.getForModelPart("shotgun").apply(shotgun);
            pose.getForModelPart("barrels").apply(barrels);
            pose.getForModelPart("shell" + firstSide).apply(shellFirst);
            if (ammo == 0) {
                pose.getForModelPart("shell" + secondSide).apply(shellSecond);
            }
        }

        RotpAnimDefinition fired = GunPlayerAnimDefinition.itemAnim(anims, "fired", displayContext);
        if (fired != null) {
            AnimFramePose firedPose = fired.calcAnimPose(0, 1, null, null);
            if (ammo < 2) {
                firedPose.getForModelPart("hammer" + firstSide).apply(hammerFirst);
            }
            if (ammo < 1) {
                firedPose.getForModelPart("hammer" + secondSide).apply(hammerSecond);
            }
        }
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        shotgun.resetPose();
        barrels.resetPose();
        shellFirst.resetPose();
        shellSecond.resetPose();
        hammerFirst.resetPose();
        hammerSecond.resetPose();
    }

    private AnimFramePose currentPose(AnimationSet anims, ItemStack itemStack, ItemDisplayContext displayContext) {
        if (GunItem.isReloading(itemStack) && itemStack.getItem() instanceof GunItem gun) {
            RotpAnimDefinition anim = GunPlayerAnimDefinition.itemAnim(anims, "reload", displayContext);
            if (anim == null) return null;

            return anim.calcAnimPose(gun.reloadAnimSeconds(itemStack, Minecraft.getInstance().level, ClientUtil.partialTick()), 1, null, null);
        }

        RotpAnimDefinition anim = GunPlayerAnimDefinition.itemAnim(anims, "shot", displayContext);
        if (anim == null) return null;

        float seconds = GunItem.secondsSinceShot(itemStack, Minecraft.getInstance().level, ClientUtil.partialTick());
        if (seconds < anim.lengthInSeconds) {
            return anim.calcAnimPose(seconds, 1, null, null);
        }

        RotpAnimDefinition equip = GunPlayerAnimDefinition.itemAnim(anims, "equip", displayContext);
        float equipSeconds = GunPlayerAnimDefinition.equipSeconds(itemStack);
        return equip != null && equipSeconds < equip.lengthInSeconds ? equip.calcAnimPose(equipSeconds, 1, null, null) : null;
    }
}
