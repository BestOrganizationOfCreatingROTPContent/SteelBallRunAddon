package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.client.gui.GuiGraphics;

public class SpinIntroductionScreen extends SpinMenuScreen {
    public SpinIntroductionScreen(Tab tab) { super(tab); }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTabs(graphics, this);
        renderPaper(graphics);
        heading(graphics, "ripples_balls.spin.menu.intro.title", "ripples_balls.spin.menu.intro.subtitle");
        int x = getWindowX(this);
        int y = getWindowY(this);

        SpinData data = minecraft.player == null ? null : PlayerPower.getPowerData(minecraft.player, AddonPlayerPowers.SPIN).orElse(null);
        if (data != null) {
            renderSpinMasteryBar(graphics, x + 13, y + 43, data);
            drawCenteredString(graphics, font, masteryLine(data), x + 115, y + 55, MASTERY_NUMBER_COLOR, false);
        }
        renderTabTooltip(graphics, this, mouseX, mouseY);
        if (data != null) renderSpinMasteryTooltip(graphics, x + 13, y + 43, data, mouseX, mouseY);
    }
}
