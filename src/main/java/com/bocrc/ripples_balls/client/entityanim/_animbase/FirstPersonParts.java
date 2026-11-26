package com.bocrc.ripples_balls.client.entityanim._animbase;

import com.github.standobyte.jojo.client.entityrender.stand.HumanoidPart;
import net.minecraft.world.entity.LivingEntity;

public interface FirstPersonParts {
    default HumanoidPart[] firstPersonParts(LivingEntity user) {
        return HumanoidPart.ARMS_ONLY;
    }
}
