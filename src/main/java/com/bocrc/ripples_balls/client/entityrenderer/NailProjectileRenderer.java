package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailProjectile;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class NailProjectileRenderer extends SimpleEntityRenderer<NailProjectile, SimpleEntityModel<NailProjectile>> {
    public NailProjectileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }
}
