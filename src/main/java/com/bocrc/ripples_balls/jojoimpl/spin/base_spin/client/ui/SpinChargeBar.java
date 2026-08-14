package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.ui;

import com.github.standobyte.jojo.client.ui.hud_power.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public class SpinChargeBar extends HudElement {

    public SpinChargeBar(String name, int x0, int y0, int width, int height) {
        super(name, x0, y0, width, height);
    }

    @Override
    public boolean shouldRender() {
        return false;
    }
    @Override
    public void renderElement(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {

    }
}
