package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinPowerType;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.input.controlscheme.AbilityControlScheme;
import com.github.standobyte.jojo.client.input.controlscheme.AllControlSchemes;
import com.github.standobyte.jojo.client.ui.hud_power.HudElement;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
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
        if (power == null || power.getPowerType() != spin) return false;
        AbilityControlScheme controls = InputHandler.getInstance().getActiveControlScheme();
        if (controls == null) return false;
        if (controls == AllControlSchemes.getForPowerType(spin)) {
            if (!knowsGoldenRectangle(power)) return false;
        }
        else if (controls == AllControlSchemes.getForPowerType(AddonStands.TUSK.get())) {
            StandPower tusk = ClientPowerCache.getPower(PowerClass.STAND);
            if (!knowsGoldenRectangle(tusk) || ActDataStandEffect.currentAct(tusk) < 1) return false;
        }
        else {
            return false;
        }
        ActionTarget aimTarget = ClientsideAim.cameraEntityAimTarget;
        return SpinUtil.isBlockGoldenRatioExample(power.getUser().level(), aimTarget.getBlockPos())
                || SpinUtil.isEntityGoldenRatioExample(aimTarget.getEntity());
    }

    private static boolean knowsGoldenRectangle(Power<?> power) {
        return power != null && power.getCurTypeData() != null && power.getCurTypeData().isSkillUnlocked("golden_rectangle");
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

