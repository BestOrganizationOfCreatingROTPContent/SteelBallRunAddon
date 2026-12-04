package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.ui.hud_power.HudElement;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHudControlsElement;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.mojang.math.Axis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import static com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData.NAIL_MAX_SPIN_CHARGE;

public class NailHudElement extends HudElement {
    public NailHudElement(String name, int x0, int y0, int width, int height) {
        super(name, x0, y0, width, height);
    }

    @Override
    public boolean shouldRender() {
        if (hud.forContainerMenu.isTrue()) return false;
        TuskPowerType tusk = AddonStands.TUSK.get();
        return PowerHudControlsElement.controlsHaveTypeAndAbility(PowerClass.STAND, tusk);
    }

    @Override
    public void renderElement(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        int x = getX();
        int y = getY();
        NailData nails = mc.player.getData(AddonDataAttachmentTypes.NAILS.get());
        StandSkin standSkin = StandSkinsLoader.getCurSkin();
        ResourceLocation texture = standSkin.getTexture(RipplesAddon.resLoc("textures/gui/nail.png"));
        ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(mc.player));
        int infiniteNail = -1;
        if (actData != null && actData.infiniteRotationCharge) {
            for (int i = 0; i < 10; i++) {
                if (nails.getNails()[i].readyToShoot() && (nails.goldenNails() == 0 || nails.getNails()[i].isGoldenRectangle())) {
                    infiniteNail = i;
                    break;
                }
            }
        }
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        for (int i = 0; i < 10; i++) {
            NailData.Nail nail = nails.getNails()[i];
            int u = !nail.nailIsPresent() ? 0
                    : nail.isGoldenRectangle() || i == infiniteNail ? 15
                    : nail.getSpinCharge() == NAIL_MAX_SPIN_CHARGE ? 10
                    : 5;
            guiGraphics.pose().pushPose();
            if (i == infiniteNail) {
                guiGraphics.pose().rotateAround(Axis.ZP.rotationDegrees(-(mc.player.tickCount + partialTick) * 36), x + 10 * i + 4, y + 4, 0);
                BlitFloat.blit(guiGraphics.pose(), mc, texture, x + 10 * i - 2, y - 2, 12, 12, 0, u, 0, 4, 4, 32, 32, ARGB.white(0.4F + 0.3F * Mth.sin((mc.player.tickCount + partialTick) * 0.3F)));
            }
            else {
                guiGraphics.pose().rotateAround(Axis.ZP.rotationDegrees(-nail.getRotationDegrees(partialTick)), x + 10 * i + 4, y + 4, 0);
            }
            BlitFloat.blit(guiGraphics.pose(), mc, texture, x + 10 * i, y, 8, 8, 0, u, 0, 4, 4, 32, 32, ARGB.white(1));
            guiGraphics.pose().popPose();
        }
    }

}
