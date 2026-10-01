package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Optional;

public class CSSelectedEntityMarker extends MarkerRenderer {
    public CSSelectedEntityMarker(Minecraft mc) {
        super("cs_select_entity", mc);
        renderThroughBlocks = true;
        useStandSkinColor = true;
    }

    @Override
    protected void render(PoseStack poseStack, Camera camera, float partialTick, StandSkin standSkin) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        super.render(poseStack, camera, partialTick, standSkin);
        RenderSystem.disableBlend();
    }

    @Override
    protected boolean shouldRender() {
        return mc.level != null;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null) return;
        standPower.userStandEffects.getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get()).ifPresent(effect -> {
            Entity tracked = effect.getTrackedEntity();
            if (tracked == null) return;
            list.add(new MarkerInstance(entityMarkerPos(tracked, partialTick), false, Optional.of(effect)));
        });
    }
}
