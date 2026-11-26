package com.bocrc.ripples_balls.client.entityanim._animbase;

import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.action.AnimInstructionTimelines;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.util.objects_java.OptionalFloat;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.HashMap;

public abstract class PlayerAnimDefinition extends RotpAnimDefinition implements FirstPersonParts {
    protected RotpAnimDefinition animationDefinition;
    protected float secondsOfAnimation;

    protected PlayerAnimDefinition() {
        super(0, OptionalFloat.empty(), new HashMap<>(), new AnimInstructionTimelines(), null);
    }

    /**
     * Pick animation for action
     */
    protected abstract boolean pickAnimation(ReplacePlayerModelEvent event);

    protected boolean playAnimation(ResourceLocation animLoc, String name, float seconds) {
        AnimationSet animSet = AnimationLoader.getInstance().getAnimSet(animLoc);
        RotpAnimDefinition anim = animSet != null ? animSet.getNamedAnim(ActionAnimIdentifier.getOrCreate(name)) : null;
        if (anim == null) return false;

        animationDefinition = anim;
        secondsOfAnimation = seconds;
        return true;
    }

    public static boolean isUnavailableToAnimPlayer(Player player) {
        return player.isSleeping() || player.isFallFlying() || player.isVisuallySwimming() || player.isSpectator();
    }

    @Override
    public float getAnimTime(LivingAnimState entityAction) {
        return secondsOfAnimation;
    }

    @Override
    public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, AnimMolangVariables animVariables, AnimFramePose prevPunchPose) {
        animationDefinition.calcAnimPose(dest, seconds, animSpeed, animVariables, prevPunchPose);
    }

    @Nullable
    public static FirstPersonParts getFirstPersonParts(LivingEntity entity) {
        ReplacePlayerModel replacement = ReplacePlayerModel.get(entity);
        if (replacement != null && replacement.animation instanceof FirstPersonParts parts) return parts;

        EntityActionInstance action = LivingComponentAction.getCurEntityAction(entity);
        return action != null && action.ability instanceof FirstPersonParts parts ? parts : null;
    }

    public static void hideLikeParent(HumanoidModel<?> parent, HumanoidModel<?> layer) {
        layer.head.visible &= parent.head.visible;
        layer.hat.visible &= parent.hat.visible;
        layer.body.visible &= parent.body.visible;
        layer.leftArm.visible &= parent.leftArm.visible;
        layer.rightArm.visible &= parent.rightArm.visible;
        layer.leftLeg.visible &= parent.leftLeg.visible;
        layer.rightLeg.visible &= parent.rightLeg.visible;
    }
}
