package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnifyParticlesEffect;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Optional;

public class TotBMagnifyParticlesMarker extends MarkerRenderer {
    public TotBMagnifyParticlesMarker(Minecraft mc) {
        super("magnify_particles", mc);
        useStandSkinColor = true;
    }

    @Override
    protected boolean shouldRender() {
        return true;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null) return;
        MagnifyParticlesEffect.getEffectsInRange(standPower, 20, mc.player).forEach(e ->
            e.getTargets().forEach(t ->
                list.add(new MarkerInstance(entityMarkerPos(t, partialTick), false, Optional.of(e))))
        );
    }
}
