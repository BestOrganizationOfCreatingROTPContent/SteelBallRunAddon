package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.renderer;

import com.github.standobyte.jojo.client.entityrender.HumanoidPlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

public class TwentyCenturyBoyModel extends HumanoidPlayerModel<LivingEntity> {
    // todo: remove this scale
    private static final float HEAD_SCALE = 1.1F;

    public TwentyCenturyBoyModel(ModelPart root) {
        super(root);
    }

    public void poseFromPlayer(HumanoidModel<?> player) {
        this.head.copyFrom(player.head);
        this.head.xScale = HEAD_SCALE;
        this.head.yScale = HEAD_SCALE;
        this.head.zScale = HEAD_SCALE;
        this.body.copyFrom(player.body);
        this.rightArm.copyFrom(player.rightArm);
        this.leftArm.copyFrom(player.leftArm);
        this.rightArmSlim.copyFrom(player.rightArm);
        this.leftArmSlim.copyFrom(player.leftArm);
        this.rightLeg.copyFrom(player.rightLeg);
        this.leftLeg.copyFrom(player.leftLeg);
    }
}
