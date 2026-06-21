package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.renderer;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import net.minecraft.world.entity.LivingEntity;

public final class TwentyCenturyBoyPoses {
    private TwentyCenturyBoyPoses() {}

    public static RotpAnimDefinition armorAnim() {
        AnimationSet animSet = AnimationLoader.getInstance().getAnimSet(AddonStands.TWENTY_CENTURY_BOY.getId());
        if (animSet == null) return null;
        return animSet.getNamedAnim(ActionAnimIdentifier.getOrCreate("twthboy.armor", false));
    }

    public static AnimFramePose armorPose(LivingEntity living, float partialTick) {
        RotpAnimDefinition anim = armorAnim();
        if (anim == null) return null;
        return anim.calcAnimPose(0.0F, 1.0F, AnimMolangVariables.extract(living, partialTick), null);
    }
}