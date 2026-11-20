package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import net.minecraft.client.Minecraft;

import java.util.List;

public class TotBMagnetBingingMarker extends MarkerRenderer {
    public TotBMagnetBingingMarker(Minecraft mc) {
        super("magnet_binding", mc);
        useStandSkinColor = true;
    }

    @Override
    protected boolean shouldRender() { return true; }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        fillWithStandEffectTargets(list, partialTick, AddonStandEffects.EFFECT_MAGNET_BINDING.get(), 20, mc, false);
    }
}
