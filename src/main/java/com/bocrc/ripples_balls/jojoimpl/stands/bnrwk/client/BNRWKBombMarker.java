package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Optional;

public class BNRWKBombMarker extends MarkerRenderer {

    public BNRWKBombMarker(Minecraft mc) {
        super("bnrwk_bomb", mc);
        renderThroughBlocks = true;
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
        standPower.userStandEffects
        .getEffectsOfType(AddonStandEffects.EFFECT_BNRWK_BOMB.get()).forEach(bomb -> {
            Entity bombTarget = bomb.getTarget();
            if (bombTarget == null || !bombTarget.isAlive()) return;
            list.add(new MarkerInstance(entityMarkerPos(bombTarget, partialTick), false, Optional.of(bomb)));
        });
    }
}
