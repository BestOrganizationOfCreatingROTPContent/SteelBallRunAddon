package com.bocrc.ripples_balls.client.entitymodel;

import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import net.minecraft.client.model.geom.ModelPart;

public class CorpseModel extends SimpleEntityModel<CorpseEntity> {

    public CorpseModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(CorpseEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
