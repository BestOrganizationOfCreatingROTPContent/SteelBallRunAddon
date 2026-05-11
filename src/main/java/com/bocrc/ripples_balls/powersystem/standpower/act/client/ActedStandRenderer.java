package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderState;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class ActedStandRenderer<
        T extends ActedStandEntity,
        S extends StandEntityRenderState,
        M extends StandEntityModel<T, S>> extends StandEntityRenderer<T, S, M> {
    public ActedStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

}
