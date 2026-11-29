package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import com.github.standobyte.jojo.client.textsymbols.IconSymbols;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinMenuScreen.*;

final class SpinSkillWidget {
    static final int SIZE = 26;
    private static final ResourceLocation LOCKED = RipplesAddon.resLoc("textures/gui/paper_style/widget/skill_frame.png");
    private static final ResourceLocation UNLOCKED = RipplesAddon.resLoc("textures/gui/paper_style/widget/skill_frame_learned.png");    final SpinUnlockableSkill skill;
    final int worldX;
    final int worldY;

    SpinSkillWidget(SpinUnlockableSkill skill, int worldX, int worldY) {
        this.skill = skill;
        this.worldX = worldX;
        this.worldY = worldY;
    }

    void draw(GuiGraphics graphics, int x, int y, boolean learned, boolean available, boolean selected) {
        BlitFloat.blit(graphics.pose(), Minecraft.getInstance(), learned ? UNLOCKED : LOCKED, x, y, SIZE, SIZE,
                0, 0, 0, SIZE, SIZE, SIZE, SIZE, BlitFloat.NO_TINT);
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
                learned || available ? BlitFloat.NO_TINT : 0x40000000);
    }

    boolean contains(int mouseX, int mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    void renderTooltip(GuiGraphics graphics, Font font, SpinData data, boolean taught, int mouseX, int mouseY) {
        boolean learned = data.isSkillUnlocked(skill.skillName);
        List<String> missing = skill.prerequisiteSkills.stream().filter(prerequisite -> !data.isSkillUnlocked(prerequisite)).toList();
        boolean available = taught && missing.isEmpty();
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(Component.translatable(skill.tlKeyName).withStyle(learned || available ? ChatFormatting.BLACK : ChatFormatting.GRAY).getVisualOrderText());
        switch (skill.implemented) {
            case WIP -> lines.add(Component.translatable("rotp_tag_wip").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).getVisualOrderText());
            case NYI -> lines.add(Component.translatable("rotp_tag_nyi").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).getVisualOrderText());
            case IMPLEMENTED -> {}
        }
        if (!learned) {
            int costColor = !available ? 0xB0B0B0 : data.getSpinMastery() >= skill.spinMasteryToUnlock ? 0x00A000 : ChatFormatting.RED.getColor();
            lines.add(Component.literal(IconSymbols.STAND_EXP + String.valueOf(skill.spinMasteryToUnlock)).withColor(costColor).getVisualOrderText());
        }
        if (Screen.hasShiftDown()) {
            if (!learned) {
                if (!taught) {
                    lines.addAll(font.split(Component.translatable("ripples_balls.spin.menu.not_taught").withStyle(ChatFormatting.RED), 200));
                }
                for (String prerequisite : missing) {
                    lines.addAll(font.split(Component.translatable("ripples_balls.spin.menu.requires", Component.translatable("jojo_ripples.skill." + prerequisite))
                            .withStyle(ChatFormatting.RED), 200));
                }
            }
            lines.addAll(font.split(skill.getDescription().copy().withStyle(ChatFormatting.DARK_GRAY), 200));
        }
        TooltipParams.set(TooltipParams.paperStyle(1));
        graphics.renderTooltip(font, lines, mouseX, mouseY);
    }
}
