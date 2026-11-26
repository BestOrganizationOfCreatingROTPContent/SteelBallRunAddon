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
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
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

    private static final ActionAnimIdentifier SHOT_ANIM = ActionAnimIdentifier.getOrCreate("shot");
    private static final ActionAnimIdentifier RELOAD_ANIM = ActionAnimIdentifier.getOrCreate("reload");
    private static final ActionAnimIdentifier EQUIP_ANIM = ActionAnimIdentifier.getOrCreate("equip");

    private static final ActionAnimIdentifier FIRED_ANIM = ActionAnimIdentifier.getOrCreate("fired");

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
        ModelPart shellLeft = barrels.getChild("shell_l");
        ModelPart shellRight = barrels.getChild("shell_r");
        ModelPart hammerLeft = shotgun.getChild("hammer_l");
        ModelPart hammerRight = shotgun.getChild("hammer_r");

        int ammo = gun.getAmmo(itemStack);
        AnimFramePose pose = currentPose(anims, itemStack);
        if (pose != null) {
            pose.getForModelPart("shotgun").apply(shotgun);
            pose.getForModelPart("barrels").apply(barrels);
            pose.getForModelPart("shell_r").apply(shellRight);
            if (ammo == 0) {
                pose.getForModelPart("shell_l").apply(shellLeft);
            }
        }

        RotpAnimDefinition fired = anims.getNamedAnim(FIRED_ANIM);
        if (fired != null) {
            AnimFramePose firedPose = fired.calcAnimPose(0, 1, null, null);
            if (ammo < 2) {
                firedPose.getForModelPart("hammer_r").apply(hammerRight);
            }
            if (ammo < 1) {
                firedPose.getForModelPart("hammer_l").apply(hammerLeft);
            }
        }
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        shotgun.resetPose();
        barrels.resetPose();
        shellLeft.resetPose();
        shellRight.resetPose();
        hammerLeft.resetPose();
        hammerRight.resetPose();
    }

    private AnimFramePose currentPose(AnimationSet anims, ItemStack itemStack) {
        if (GunItem.isReloading(itemStack) && itemStack.getItem() instanceof GunItem gun) {
            RotpAnimDefinition anim = anims.getNamedAnim(RELOAD_ANIM);
            if (anim == null) return null;

            return anim.calcAnimPose(gun.reloadAnimSeconds(itemStack, Minecraft.getInstance().level, ClientUtil.partialTick()), 1, null, null);
        }

        RotpAnimDefinition anim = anims.getNamedAnim(SHOT_ANIM);
        if (anim == null) return null;

        float seconds = GunItem.secondsSinceShot(itemStack, Minecraft.getInstance().level, ClientUtil.partialTick());
        if (seconds < anim.lengthInSeconds) {
            return anim.calcAnimPose(seconds, 1, null, null);
        }

        RotpAnimDefinition equip = anims.getNamedAnim(EQUIP_ANIM);
        float equipSeconds = GunPlayerAnimDefinition.equipSeconds(itemStack);
        return equip != null && equipSeconds < equip.lengthInSeconds ? equip.calcAnimPose(equipSeconds, 1, null, null) : null;
    }
}
