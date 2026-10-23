package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinPowerType;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.GoldenRatioUtil;
import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.client.ui.hud_power.Bars;
import com.github.standobyte.jojo.client.ui.hud_power.HudElement;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class GoldenRatioIndicator extends HudElement {
    public static GoldenRatioIndicator goldenRatioIndicator;
    public static final ResourceLocation GOLDEN_RECTANGLE = RipplesAddon.resLoc("textures/gui/spin/skills/golden_rectangle.png");

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void addHud(RegisterGuiLayersEvent event) {
        PowerHud.AbilityHud hud = PowerHud.abilityHUDInstance;
        if (hud != null) {
            hud.addElement(goldenRatioIndicator = new GoldenRatioIndicator("golden_ratio_indicator", HudElement.SnappingH.CENTER, HudElement.SnappingV.CENTER, -16, -16, 32, 32));
        }
    }

    public GoldenRatioIndicator(String name, SnappingH snappingHorizontal, SnappingV snappingVertical,
                    int xOffset, int yOffset, int width, int height) {
        super(name, snappingHorizontal, snappingVertical, xOffset, yOffset, width, height);
    }

    @Override
    public boolean shouldRender() {
        if (hud.forContainerMenu.isTrue()) return false;
        SpinPowerType spin = AddonPlayerPowers.SPIN.get();
        Power<?> power = ClientPowerCache.getPower(spin.getPowerClass());
        if (power == null) return false;
        ActionTarget aimTarget = ClientsideAim.cameraEntityAimTarget;
        return (GoldenRatioUtil.isBlockGoldenRatioExample(power.getUser().level(), aimTarget.getBlockPos())
                || GoldenRatioUtil.isEntityGoldenRatioExample(aimTarget.getEntity()))
                && aimTarget.getType() != ActionTarget.TargetType.EMPTY;
    }

    @Override
    public void renderElement(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();

        int crosshairX = (guiGraphics.guiWidth() - 15) / 2;
        int crosshairY = (guiGraphics.guiHeight() - 15) / 2;

        float width = getWidth();
        float height = getHeight();
        float x = crosshairX - width / 4;
        float y = crosshairY - height / 4;
        int color = ARGB.white(0.5f);
        BlitFloat.blit(guiGraphics.pose(), mc, GOLDEN_RECTANGLE,
                x, y, width, height, 0,
                color);
    }
}

