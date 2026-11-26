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

public class WinchesterRenderer extends CustomItemRenderer {
    public WinchesterRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("winchester_rifle"), RipplesAddon.resLoc("textures/item/winchester_rifle.png"));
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

    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("winchester_rifle"));
        AnimFramePose pose = anims != null ? currentPose(anims, itemStack) : null;
        if (pose == null) {
            super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
            return;
        }

        ModelPart rifle = model.getModelRoot().getChild("winchester_rifle");
        ModelPart lever = rifle.getChild("lever");
        ModelPart hammer = rifle.getChild("hammer");
        ModelPart shell = rifle.getChild("shell");

        pose.getForModelPart("winchester_rifle").apply(rifle);
        pose.getForModelPart("lever").apply(lever);
        pose.getForModelPart("hammer").apply(hammer);
        pose.getForModelPart("shell").apply(shell);
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        rifle.resetPose();
        lever.resetPose();
        hammer.resetPose();
        shell.resetPose();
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
