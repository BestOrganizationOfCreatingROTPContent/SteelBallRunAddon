package com.bocrc.ripples_balls.client.entityanim;

import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.action.AnimInstructionTimelines;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose.ModelPartFrame;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.util.objects_java.OptionalFloat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Consumer;

public class SmoothAnimTransition extends RotpAnimDefinition {
    public float transitionTicks = 5;

    @Nullable
    public RotpAnimDefinition anim;
    @Nullable
    public ActionAnimIdentifier animId;
    public float time;
    public float swingProgress;
    public boolean swingRightArm = true;
    public float transitionStart = -1;
    public final AnimFramePose transitionFrom = new AnimFramePose();
    @Nullable
    public Consumer<AnimFramePose> extraPose = null;

    public SmoothAnimTransition() {
        super(0, OptionalFloat.empty(), Map.of(), new AnimInstructionTimelines(), null);
    }

    public SmoothAnimTransition setAnim(LivingEntity entity, ActionAnimIdentifier animId, @Nullable RotpAnimDefinition anim, float time, float partialTick) {
        if (this.animId != null && animId != this.animId) {
            AnimFramePose lastPose = ((AnimatedEntity) entity).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
            if (lastPose != null) {
                lastPose.copyTo(transitionFrom);
                transitionStart = time;
            }
        }

        this.animId = animId;
        this.anim = anim;
        this.time = time;
        this.swingProgress = entity.getAttackAnim(partialTick);
        this.swingRightArm = (entity.swingingArm == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
        return this;
    }

    @Override
    public float getAnimTime(LivingAnimState entityAction) {
        return anim != null ? anim.getAnimTime(entityAction) : 0;
    }

    @Override
    public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, @Nullable AnimMolangVariables animVariables, @Nullable AnimFramePose prevPunchPose) {
        if (anim == null) return;

        anim.calcAnimPose(dest, anim.getAnimTime(time), animSpeed, animVariables, prevPunchPose);
        if (extraPose != null) extraPose.accept(dest);
        applyTransition(dest);
        applySwing(dest);
    }

    //HumanoidModel#setupAttackAnimation
    protected void applySwing(AnimFramePose dest) {
        if (swingProgress <= 0) return;
        applyArmSwing(dest, swingRightArm, swingProgress);
    }

    public static void applyArmSwing(AnimFramePose dest, boolean rightArm, float swingProgress) {
        float f = 1 - swingProgress;
        f = 1 - f * f * f * f;
        ModelPartFrame arm = dest.getForModelPart(rightArm ? "right_arm" : "left_arm");
        arm.rotationOffset.x -= (float) (Math.sin(f * Math.PI) * 1.2 + Math.sin(swingProgress * Math.PI) * 0.75);
        float yRot = (float) (Math.sin(Math.sqrt(swingProgress) * Math.PI * 2) * 0.4);
        arm.rotationOffset.y += rightArm ? yRot : -yRot;
    }

    protected void applyTransition(AnimFramePose dest) {
        if (transitionStart < 0) return;

        float t = (time - transitionStart) / transitionTicks;
        if (t >= 1 || t < 0) {
            transitionStart = -1;
            return;
        }

        t = t * t * (3 - 2 * t);
        for (var modelPartPose : transitionFrom.pose.entrySet()) {
            dest.getForModelPart(modelPartPose.getKey());
        }
        for (var modelPartPose : dest.pose.entrySet()) {
            ModelPartFrame from = transitionFrom.getIfPresent(modelPartPose.getKey());
            lerp(from != null ? from : ZERO, modelPartPose.getValue(), t);
        }
    }

    protected static final ModelPartFrame ZERO = new ModelPartFrame();

    protected static void lerp(ModelPartFrame from, ModelPartFrame to, float t) {
        from.positionOffset.lerp(to.positionOffset, t, to.positionOffset);
        from.rotationOffset.lerp(to.rotationOffset, t, to.rotationOffset);
        from.scaleOffset.lerp(to.scaleOffset, t, to.scaleOffset);
    }

    public static SmoothAnimTransition fromLastFrame(LivingEntity entity) {
        ReplacePlayerModel lastFrame = ReplacePlayerModel.get(entity);
        return lastFrame != null && lastFrame.animation instanceof SmoothAnimTransition __ ? __ : new SmoothAnimTransition();
    }

}