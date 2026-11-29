package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.textsymbols.IconSymbols;
import com.github.standobyte.jojo.client.ui.hud_power.Bars;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import net.minecraft.ChatFormatting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

abstract class SpinMenuScreen extends Screen implements IJojoMenuScreen {
    public static final ResourceLocation PAPER = RipplesAddon.resLoc("textures/gui/paper_style/spin_scroll.png");
    protected static final int INK = 0x6B5338;
    protected static final int MUTED = 0xA88D68;
    protected static final int GREEN = 0xFF26C050;
    protected static final int GOLD = 0xAF852E;
    protected static final int MASTERY_NUMBER_COLOR = 0x00A000;
    protected final TabCategory category;
    protected final Tab tab;

    protected SpinMenuScreen(Tab tab) {
        super(Component.empty());
        this.category = tab.getCategory();
        this.tab = tab;
    }

    @Override public TabCategory getTabCategory() { return category; }
    @Override public Tab getTab() { return tab; }

    protected void renderPaper(GuiGraphics graphics) {
        int width = getWindowWidth();
        int height = getWindowHeight();
        BlitFloat.blit(graphics.pose(), Minecraft.getInstance(), PAPER,
                getWindowX(this), getWindowY(this), width, height, 0,
                0, 0, width, height, 256, 256,
                BlitFloat.NO_TINT);
    }

    protected void heading(GuiGraphics graphics, String key, String subtitle) {
        int x = getWindowX(this);
        int y = getWindowY(this);
        drawCenteredString(graphics, Minecraft.getInstance().font, Component.translatable(key), x + 115, y + 14, INK, false);
        drawCenteredString(graphics, Minecraft.getInstance().font, Component.translatable(subtitle), x + 115, y + 27, MUTED, false);
        graphics.fill(x, y + 39, x + 230, y + 40, 0xFFB8A887);
    }

    public static void drawCenteredString(GuiGraphics guiGraphics, Font font, Component text, int x, int y, int color, boolean dropShadow) {
        FormattedCharSequence formattedcharsequence = text.getVisualOrderText();
        guiGraphics.drawString(font, formattedcharsequence, x - font.width(text) / 2, y, color, dropShadow);
    }

    public static void renderSpinMasteryBar(GuiGraphics guiGraphics, int x, int y, SpinData spinData) {
        float value = spinData.getSpinMastery();
        float maxValue = spinData.getMaxSpinMasteryPossible();
        if (maxValue <= 0) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Bars.renderHorizontalBar(guiGraphics.pose(), x, y, Math.min(value / maxValue, 1), GREEN, 1);
    }

    public static void renderSpinMasteryTooltip(GuiGraphics guiGraphics, int x, int y, SpinData spinData, int mouseX, int mouseY) {
        if (mouseX < x || mouseX >= x + Bars.HORIZONTAL_LENGTH || mouseY < y || mouseY >= y + Bars.HORIZONTAL_WIDTH) return;
        TooltipParams.set(TooltipParams.paperStyle(1));
        guiGraphics.renderComponentTooltip(Minecraft.getInstance().font, List.of(
                Component.translatable("ripples_balls.spin.menu.mastery").withStyle(ChatFormatting.BLACK),
                masteryLine(spinData).append(" / " + Mth.floor(spinData.getMaxSpinMasteryPossible()))), mouseX, mouseY);
    }

    public static MutableComponent masteryLine(SpinData spinData) {
        return Component.literal(IconSymbols.STAND_EXP + String.valueOf(Mth.floor(Math.min(spinData.getSpinMastery(), spinData.getMaxSpinMasteryPossible()))))
                .withColor(MASTERY_NUMBER_COLOR);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (clickTab(mouseX, mouseY, button, this)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
