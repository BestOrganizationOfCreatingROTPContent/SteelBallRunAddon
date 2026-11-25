package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import net.minecraft.client.Minecraft;

import java.util.List;

public class TotBEntityMagnetsMarker extends MarkerRenderer {
    public TotBEntityMagnetsMarker(Minecraft mc) {
        super("entity_magnets", mc);
        useStandSkinColor = true;
    }

    @Override
    protected boolean shouldRender() {
        return true;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        fillWithStandEffectTargets(list, partialTick, AddonStandEffects.EFFECT_ENTITY_MAGNETS.get(), 20, mc, false);
    }
}
