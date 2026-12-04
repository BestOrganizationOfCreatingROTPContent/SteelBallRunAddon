package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.textsymbols.IconSymbols;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.stand.StandSkillsScreen;
import com.github.standobyte.jojo.client.ui.skill_tree.Sprites32x32;
import com.github.standobyte.jojo.client.ui.skill_tree.StandSkillIconRenderer;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill.DevStatus;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

final class SpinSkillWidget {
    static final int SIZE = 26;
    final SpinUnlockableSkill skill;
    final int worldX;
    final int worldY;

    SpinSkillWidget(SpinUnlockableSkill skill, int worldX, int worldY) {
        this.skill = skill;
        this.worldX = worldX;
        this.worldY = worldY;
    }

    void draw(GuiGraphics graphics, int x, int y, boolean learned, ConditionCheck canUnlock, boolean selected) {
        Sprites32x32 frameSprites = learned ? StandSkillsScreen.SKILL_SQUARE_UNLOCKED
                : canUnlock.positive() ? StandSkillsScreen.SKILL_SQUARE_UNLOCKABLE
                : StandSkillsScreen.SKILL_SQUARE_CLOSED;
        if (frameSprites.background() != null) {
            graphics.blitSprite(frameSprites.background(), x - 3, y - 3, 32, 32);
        }
        if (selected) {
            graphics.fill(x + 2, y + 2, x + 24, y + 3, SpinMenuScreen.INK);
            graphics.fill(x + 2, y + 23, x + 24, y + 24, SpinMenuScreen.INK);
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BlitFloat.blit(graphics.pose(),
                Minecraft.getInstance(),
                skill.getIcon(),
                x + 5,
                y + 5,
                16, 16,
                0,
                0, 0,
                16, 16,
                16, 16,
                StandSkillIconRenderer.skillSpriteColor(drawnAsSilhouette(learned, canUnlock)));
        if (frameSprites.foreground() != null) {
            graphics.blitSprite(frameSprites.foreground(), x - 3, y - 3, 32, 32);
        }
    }

    static boolean drawnAsSilhouette(boolean learned, ConditionCheck canUnlock) {
        return !learned && !canUnlock.positive() && canUnlock != SpinUnlockableSkill.NOT_ENOUGH_MASTERY;
    }

    boolean contains(int mouseX, int mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    static int getMasteryCostColor(ConditionCheck canUnlock) {
        if (canUnlock.positive()) {
            return StandSkillsScreen.STAND_EXP_NUMBER_COLOR;
        }
        if (canUnlock == SpinUnlockableSkill.NOT_ENOUGH_MASTERY) {
            return ChatFormatting.RED.getColor();
        }
        return 0xB0B0B0;
    }

    void renderTooltip(GuiGraphics graphics, Font font, SpinData data, ConditionCheck canUnlock, int mouseX, int mouseY) {
        boolean isSkillUnlocked = data.isSkillUnlocked(skill.skillName);
        List<FormattedCharSequence> lines = new ArrayList<>();
        ChatFormatting nameColor;
        if (isSkillUnlocked) {
            nameColor = ChatFormatting.DARK_GREEN;
        }
        else if (canUnlock.positive() || canUnlock == SpinUnlockableSkill.NOT_ENOUGH_MASTERY) {
            nameColor = ChatFormatting.BLACK;
        }
        else {
            nameColor = ChatFormatting.GRAY;
        }
        lines.add(Component.translatable(skill.tlKeyName).withStyle(nameColor).getVisualOrderText());

        switch (skill.implemented) {
            case WIP -> lines.add(Component.translatable("rotp_tag_wip")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).getVisualOrderText());
            case NYI -> lines.add(Component.translatable("rotp_tag_nyi")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).getVisualOrderText());
            case IMPLEMENTED -> {}
        }

        if (!isSkillUnlocked && skill.implemented != DevStatus.NYI) {
            Component masteryCost = Component.literal(IconSymbols.STAND_EXP + String.valueOf(skill.spinMasteryToUnlock))
                    .withStyle(Style.EMPTY.withColor(getMasteryCostColor(canUnlock)));
            lines.add(masteryCost.getVisualOrderText());
        }

        if (Screen.hasShiftDown()) {
            if (!canUnlock.positive() && canUnlock.warning() != null) {
                lines.addAll(font.split(canUnlock.warning().copy()
                        .withStyle(ChatFormatting.RED), 200));
            }
            lines.addAll(font.split(skill.getDescription().copy()
                    .withStyle(ChatFormatting.DARK_GRAY), 200));
        }
        else {
            lines.add(Component.translatable("jojo_ripples.stand_skills.shift_hint")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC).getVisualOrderText());
        }

        TooltipParams.set(TooltipParams.paperStyle(1));
        graphics.renderTooltip(font, lines, mouseX, mouseY);
    }
}
