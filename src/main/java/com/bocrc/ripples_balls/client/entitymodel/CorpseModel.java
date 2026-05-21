package com.bocrc.ripples_balls.client.entitymodel;

import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

public class CorpseModel extends SimpleEntityModel<CorpseEntity> {
    public static final AnimationDefinition menu_pose = AnimationDefinition.Builder.withLength(0.0F)
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 15.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(1.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-1.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
            ))
            .build();

    public CorpseModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(CorpseEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyStatic(menu_pose);
        Minecraft mc = Minecraft.getInstance();
        Arrays.stream(CorpseHolder.CorpseParts.values()).forEach(corpsePart -> this.root().getAllParts().forEach(modelPart -> {
            String corpsePartName = corpsePart.name().toLowerCase();
            if (this.getAnyDescendantWithName(corpsePartName).isPresent() && mc.player != null) {
                this.getAnyDescendantWithName(corpsePartName).get().visible =
                        mc.player.getData(AddonDataAttachmentTypes.CORPSE_HOLDER.get()).getPart(corpsePart) != null
                                ||
                        ItemStack.EMPTY.equals(mc.player.getData(AddonDataAttachmentTypes.CORPSE_HOLDER.get())
                                .getPart(corpsePart));
                if (mc.player.getData(AddonDataAttachmentTypes.CORPSE_HOLDER.get()).getPart(corpsePart) != null && corpsePartName.contains("eyes")) {
                    this.getAnyDescendantWithName("right_eye").get().visible = mc.player.getData(AddonDataAttachmentTypes.CORPSE_HOLDER.get()).getPart(corpsePart).getCount() >= 1;
                    this.getAnyDescendantWithName("left_eye").get().visible = mc.player.getData(AddonDataAttachmentTypes.CORPSE_HOLDER.get()).getPart(corpsePart).getCount() > 1;
                }
            }
        }));

    }
}
