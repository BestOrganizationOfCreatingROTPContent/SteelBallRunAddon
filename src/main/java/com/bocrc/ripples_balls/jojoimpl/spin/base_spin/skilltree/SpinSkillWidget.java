package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinMenuScreen.*;

final class SpinSkillWidget {
    static final int SIZE = 26;
    private static final ResourceLocation LOCKED = RipplesAddon.resLoc("textures/gui/paper_style/widget/frame_texture_locked.png");
    private static final ResourceLocation UNLOCKED = RipplesAddon.resLoc("textures/gui/paper_style/widget/frame_texture_unlocked.png");
    final SpinUnlockableSkill skill;
    final int worldX;
    final int worldY;

    SpinSkillWidget(SpinUnlockableSkill skill, int worldX, int worldY) {
        this.skill = skill;
        this.worldX = worldX;
        this.worldY = worldY;
    }

    void draw(GuiGraphics graphics, int x, int y, boolean learned, boolean available, boolean selected) {
        boolean future = skill.implemented != UnlockableSkill.DevStatus.IMPLEMENTED;
        BlitFloat.blit(graphics.pose(), Minecraft.getInstance(), learned ? UNLOCKED : LOCKED, x, y, SIZE, SIZE,
                0, 0, 0, SIZE, SIZE, SIZE, SIZE, BlitFloat.NO_TINT);
        int color = future ? 0xFF77716A : learned ? GREEN : available ? GOLD : MUTED;
        graphics.fill(x + 4, y + 4, x + 22, y + 22, color);
        if (selected) {
            graphics.fill(x + 2, y + 2, x + 24, y + 3, SpinMenuScreen.INK);
            graphics.fill(x + 2, y + 23, x + 24, y + 24, SpinMenuScreen.INK);
        }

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
                BlitFloat.NO_TINT);
    }

    boolean contains(int mouseX, int mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    List<Component> skillDetails(SpinData data, boolean altHeld) {
        String state = skill.implemented != UnlockableSkill.DevStatus.IMPLEMENTED ? "future"
                : data.isSkillUnlocked(skill.skillName) ? "learned"
                : skill.prerequisiteSkills.stream().allMatch(data::isSkillUnlocked) ? "available" : "locked";
        List<Component> lines = new ArrayList<>();
        if (state.equals("learned") || state.equals("available")) {
            lines.add(Component.translatable(skill.tlKeyName));
        }
        else {
            lines.add(Component.literal("???").withColor(GOLD));
        }

        lines.add(Component.translatable("ripples_balls.spin.menu.state." + state).withColor(GOLD));
        if (!state.equals("learned")) {
            lines.add(Component.translatable("ripples_balls.spin.menu.requires"));
            lines.add(Component.translatable("ripples_balls.spin.menu.mastery_cost", skill.spinMasteryToUnlock).withColor(getRequirementComponentColor(skill.spinMasteryToUnlock <= data.getSpinMastery())));
            if (!skill.prerequisiteSkills.isEmpty()) {
                for (String prerequisite : skill.prerequisiteSkills) {
                    lines.add(Component.translatable("jojo_ripples.skill." + prerequisite).withColor(getRequirementComponentColor(data.isSkillUnlocked(prerequisite))));
                }
            }
        }
        lines.add(Component.empty());
        if (altHeld) {
           lines.add(skill.getDescription());
        }
        else {
            lines.add(Component.translatable("ripples_balls.spin.menu.show_desc").withColor(SpinMenuScreen.INK));
        }
        return lines;
    }

    private int getRequirementComponentColor(boolean achieved) {
        return achieved ? GREEN : MUTED;
    }
}
