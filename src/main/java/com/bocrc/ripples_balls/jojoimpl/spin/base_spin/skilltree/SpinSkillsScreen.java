package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.settings.KeyModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.SpinClientUtil.spinData;

public class SpinSkillsScreen extends SpinMenuScreen {

    protected static final Map<String, Point> POSITIONS = Map.ofEntries(
            Map.entry("charge_spin", new Point(8, 70)),

            Map.entry("body_spin_charge", new Point(8, 104)),
            Map.entry("spin_rotate_enemy", new Point(8, 138)),
            Map.entry("tighten_skin", new Point(48, 104)),
            Map.entry("spin_push", new Point(48, 138)),
            Map.entry("bleeding_removal", new Point(88, 104)),
            Map.entry("mount_dash", new Point(88, 138)),
            Map.entry("spin_leap", new Point(128, 138)),
            Map.entry("unexpected_usages", new Point(128, 104)),

            Map.entry("projectile_spin", new Point(8, 36)),
            Map.entry("throw_disarming_ball", new Point(48, 36)),
            Map.entry("throw_redirecting_ball", new Point(88, 36)),
            Map.entry("throw_scanning_ball", new Point(48, 2)),
            Map.entry("optical_illusions", new Point(88, 2)),
            Map.entry("ball_creation", new Point(48, 70)),

            Map.entry("golden_rectangle", new Point(168, 70)));

    protected record Point(int x, int y) {}

    protected String selected = "charge_spin";

    public SpinSkillsScreen(Tab tab) { super(tab); }

    public static List<SpinSkillWidget> widgets(PlayerPowerData data) {
        List<SpinSkillWidget> result = new ArrayList<>();
        if (data == null) return result;
        for (var entry : POSITIONS.entrySet()) {
            SpinUnlockableSkill skill = (SpinUnlockableSkill) data.getAllSkills().get(entry.getKey());
            if (skill != null) result.add(new SpinSkillWidget(skill, entry.getValue().x, entry.getValue().y));
        }
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTabs(graphics, this);
        renderScreen(graphics, mouseX, mouseY);
    }

    protected void renderScreen(GuiGraphics graphics, int mouseX, int mouseY) {
        renderPaper(graphics);
        heading(graphics, "ripples_balls.spin.menu.skills.title", "ripples_balls.spin.menu.skills.subtitle");
        int x = getWindowX(this), y = getWindowY(this);
        int treeX = x + 13, treeY = y + 47, treeRight = x + 217, treeBottom = y + 212;
        graphics.fill(treeX, treeY, treeRight, treeBottom, 0x44B8A887);

        PlayerPowerData data = spinData();
        List<SpinSkillWidget> nodes = widgets(data);
        graphics.enableScissor(treeX, treeY, treeRight, treeBottom);
        for (SpinSkillWidget node : nodes) {
            for (String prerequisite : node.skill.prerequisiteSkills) {
                Point from = POSITIONS.get(prerequisite);
                if (from == null) continue;
                int x1 = treeX + from.x + 13, y1 = treeY + from.y + 13;
                int x2 = treeX + node.worldX + 13, y2 = treeY + node.worldY + 13;
                boolean learned = data != null && data.isSkillUnlocked(prerequisite);
                int color = learned ? 0xFFFFFFFF : 0xFF9B907C;
                int width = 2;
                if (learned) {
                    width = 1;
                    graphics.fill(Math.min(x1, x2) - 1, y1 - 1, Math.max(x1, x2) + 2, y1 + 2, 0xFF000000);
                    graphics.fill(x2 - 1, Math.min(y1, y2) - 1, x2 + 2, Math.max(y1, y2) + 2, 0xFF000000);
                }
                graphics.fill(Math.min(x1, x2), y1, Math.max(x1, x2) + 1, y1 + width, color);
                graphics.fill(x2, Math.min(y1, y2), x2 + width, Math.max(y1, y2) + 1, color);
            }
        }
        SpinSkillWidget hovered = null;
        for (SpinSkillWidget node : nodes) {
            int nodeX = treeX + node.worldX, nodeY = treeY + node.worldY;
            boolean learned = data != null && data.isSkillUnlocked(node.skill.skillName);
            boolean available = data != null && node.skill.prerequisiteSkills.stream().allMatch(data::isSkillUnlocked);
            node.draw(graphics, nodeX, nodeY, learned, available, selected.equals(node.skill.skillName));
            if (mouseX >= treeX && mouseX < treeRight && mouseY >= treeY && mouseY < treeBottom
                    && node.contains(mouseX, mouseY, nodeX, nodeY)) hovered = node;
        }
        graphics.disableScissor();
        boolean altHeld = InputHandler.getInstance().getCurModifier() == KeyModifier.ALT;
        if (hovered != null) graphics.renderComponentTooltip(font, hovered.skillDetails(spinData(), altHeld), mouseX, mouseY);
        renderTabTooltip(graphics, this, mouseX, mouseY);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && inTree(mouseX, mouseY)) {
            for (SpinSkillWidget node : widgets(spinData())) {
                if (node.contains((int) mouseX, (int) mouseY,
                        getWindowX(this) + 13 + node.worldX,
                        getWindowY(this) + 47 + node.worldY )) {
                    selected = node.skill.skillName;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected boolean inTree(double mouseX, double mouseY) {
        return mouseX >= getWindowX(this) + 13 && mouseX < getWindowX(this) + 217
                && mouseY >= getWindowY(this) + 47 && mouseY < getWindowY(this) + 212;
    }
}
