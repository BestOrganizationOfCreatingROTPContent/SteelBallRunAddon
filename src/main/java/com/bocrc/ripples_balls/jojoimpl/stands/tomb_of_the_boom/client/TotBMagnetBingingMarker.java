package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TotBMagnetBingingMarker extends MarkerRenderer {
    public TotBMagnetBingingMarker(Minecraft mc) {
        super("magnet_binding", mc);
        useStandSkinColor = true;
    }

    @Override
    protected boolean shouldRender() {
        return true;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        updateLatest(list, partialTick);
        updateEffectMarkers(list, partialTick);
    }

    private void updateLatest(List<MarkerInstance> list, float partialTick) {
        if (mc.player == null || mc.level == null) return;
        UUID uuid = mc.player.getData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID);
        LivingEntity latestTarget = mc.level.getEntities().get(uuid) instanceof LivingEntity l ? l : null;

        if (latestTarget == null) return;

        if (latestTarget.isAlive() && mc.player.distanceTo(latestTarget) <= 20)
            list.add(new MarkerInstance(entityMarkerPos(latestTarget, partialTick), true, Optional.empty()));
    }

    private void updateEffectMarkers(List<MarkerInstance> list, float partialTick) {
        if (mc.player == null || mc.level == null) return;
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null) return;
        UUID uuid = mc.player.getData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID);
        LivingEntity latestTarget = mc.level.getEntities().get(uuid) instanceof LivingEntity l ? l : null;
        MagnetBindingEffect.getEffectsInRange(standPower, 20, mc.player).forEach(e -> {
            list.add(new MarkerInstance(entityMarkerPos(e.target, partialTick), false, Optional.of(e)));
            if (latestTarget != e.chainedWith)
                list.add(new MarkerInstance(entityMarkerPos(e.chainedWith, partialTick), false, Optional.of(e)));
        });
    }
}
