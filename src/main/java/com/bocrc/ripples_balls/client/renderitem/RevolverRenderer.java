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
    private static final ActionAnimIdentifier EQUIP_ANIM = ActionAnimIdentifier.getOrCreate("equip");

    // todo: better animation handler
    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        if (!(itemStack.getItem() instanceof GunItem gun)) {
            super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
            return;
        }

        ModelPart revolver = model.getModelRoot().getChild("revolver");
        ModelPart cylinder = revolver.getChild("cylinder");
        ModelPart hammer = revolver.getChild("hammer");
        ModelPart crane = revolver.getChild("crane");

        float partialTick = ClientUtil.partialTick();
        int spent = gun.getMaxAmmo() - gun.getAmmo(itemStack);
        float chamberAngle = Mth.TWO_PI / gun.getMaxAmmo();
        int loaded = 0;
        boolean ejecting = false;
        float ejectProgress = 0;

        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("revolver"));
        RotpAnimDefinition anim = anims != null ? anims.getNamedAnim(RELOAD_ANIM) : null;
        if (anim != null && GunItem.isReloading(itemStack)) {
            GunItem.ReloadTiming timing = gun.getReloadTiming();
            float seconds = gun.reloadAnimSeconds(itemStack, Minecraft.getInstance().level, partialTick);
            AnimFramePose pose = anim.calcAnimPose(seconds, 1, null, null);
            pose.getForModelPart("revolver").apply(revolver);
            pose.getForModelPart("cylinder").apply(cylinder);
            pose.getForModelPart("hammer").apply(hammer);
            pose.getForModelPart("crane").apply(crane);

            float outroStart = timing.introSeconds() + timing.animRounds() * timing.roundSeconds();
            float rounds = (seconds - timing.introSeconds()) / timing.roundSeconds() - (timing.animRounds() - spent);
            if (seconds < timing.introSeconds()) {
                cylinder.zRot = Mth.lerp(seconds / timing.introSeconds(), spent, gun.getMaxAmmo()) * chamberAngle;
                ejecting = true;
                ejectProgress = (seconds - 0.58f) / 0.2f;
            } else if (seconds < outroStart) {
                int round = Mth.floor(rounds);
                float phase = rounds - round;
                float turn = Mth.clamp((phase - 0.65f) / 0.35f, 0, 1);
                cylinder.zRot = (round + turn) * chamberAngle;
                loaded = phase > 0.4f ? round + 1 : round;
            } else {
                float spin = Mth.clamp((seconds - outroStart - 0.1f) / 0.6f, 0, 1);
                float eased = 1 - (1 - spin) * (1 - spin);
                cylinder.zRot = Mth.lerp(eased, spent, gun.getMaxAmmo() * 3) * chamberAngle;
                loaded = spent;
            }
        } else {
            float turnSeconds = 0.1f;
            float turn = Math.min(GunItem.secondsSinceShot(itemStack, Minecraft.getInstance().level, partialTick) / turnSeconds, 1);
            cylinder.zRot = (spent - 1 + turn) * chamberAngle;

            float equipSeconds = GunPlayerAnimDefinition.equipSeconds(itemStack);
            float equipSpinSeconds = 0.65f;
            float equipSpin = 1 - Math.min(equipSeconds / equipSpinSeconds, 1);
            cylinder.zRot += equipSpin * equipSpin * Mth.TWO_PI * 3;

            RotpAnimDefinition equip = anims != null ? anims.getNamedAnim(EQUIP_ANIM) : null;
            if (equip != null && equipSeconds < equip.lengthInSeconds) {
                equip.calcAnimPose(equipSeconds, 1, null, null).getForModelPart("hammer").apply(hammer);
            }
        }

        for (int i = 0; i < gun.getMaxAmmo(); i++) {
            ModelPart round = cylinder.getChild("round" + i);
            round.resetPose();
            round.visible = !GunItem.isReloading(itemStack) || i >= spent || i < loaded;
            if (ejecting && i < spent && ejectProgress < 1) {
                round.visible = true;
                float eject = Math.max(ejectProgress, 0);
                round.z += eject * 4;
                round.y += eject * eject * 3;
            }
        }
        super.doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);

        revolver.resetPose();
        cylinder.resetPose();
        hammer.resetPose();
        crane.resetPose();
    }
}
