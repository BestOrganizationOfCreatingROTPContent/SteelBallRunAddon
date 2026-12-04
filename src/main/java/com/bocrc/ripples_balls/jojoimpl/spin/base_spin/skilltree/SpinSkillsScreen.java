package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.PaperButton;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import net.minecraft.client.Minecraft;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.unlockableskill.ClLearnSkillPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.util.Mth;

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

    public static SpinSkillWidget hoveredNode(List<SpinSkillWidget> nodes, int treeX, int treeY, int treeRight, int treeBottom, int mouseX, int mouseY) {
        if (mouseX < treeX || mouseX >= treeRight || mouseY < treeY || mouseY >= treeBottom) return null;
        for (SpinSkillWidget node : nodes) {
            if (node.contains(mouseX, mouseY, treeX + node.worldX, treeY + node.worldY)) return node;
        }
        return null;
    }

    public static void drawLinks(GuiGraphics graphics, List<SpinSkillWidget> nodes, PlayerPowerData data, int treeX, int treeY, SpinSkillWidget hovered) {
        for (SpinSkillWidget node : nodes) {
            forEachLink(node, treeX, treeY, (x1, y1, x2, y2, __) -> drawLink(graphics, x1, y1, x2, y2, 1, 0xFF000000));
        }
        for (SpinSkillWidget node : nodes) {
            forEachLink(node, treeX, treeY, (x1, y1, x2, y2, __) -> drawLink(graphics, x1, y1, x2, y2, 0, 0xFFFFFFFF));
        }
        if (hovered != null) {
            forEachLink(hovered, treeX, treeY, (x1, y1, x2, y2, parent) ->
                    drawLink(graphics, x1, y1, x2, y2, 0, data != null && data.isSkillUnlocked(parent) ? 0xFF00FF00 : 0xFFFF0000));
        }
    }

    private interface Link {
        void accept(int x1, int y1, int x2, int y2, String parent);
    }

    private static void forEachLink(SpinSkillWidget node, int treeX, int treeY, Link link) {
        for (String prerequisite : node.skill.prerequisiteSkills) {
            Point from = POSITIONS.get(prerequisite);
            if (from == null) continue;
            link.accept(treeX + from.x + 13, treeY + from.y + 13, treeX + node.worldX + 13, treeY + node.worldY + 13, prerequisite);
        }
    }

    private static void drawLink(GuiGraphics graphics, int x1, int y1, int x2, int y2, int outline, int color) {
        graphics.fill(Math.min(x1, x2) - outline, y1 - outline, Math.max(x1, x2) + 1 + outline, y1 + 1 + outline, color);
        graphics.fill(x2 - outline, Math.min(y1, y2) - outline, x2 + 1 + outline, Math.max(y1, y2) + 1 + outline, color);
    }

    protected Button resetSkillsButton;
    protected Button learnAllSkillsButton;

    @Override
    protected void init() {
        int x = getWindowX(this);
        int y = getWindowY(this);
        resetSkillsButton = addRenderableWidget(resetSkillsButton(x + getWindowWidth() + 4, y + getWindowHeight() - 24));
        learnAllSkillsButton = addRenderableWidget(learnAllSkillsButton(x + getWindowWidth() + 4, y + getWindowHeight() - 48));
    }

    public static Button resetSkillsButton(int x, int y) {
        Button button = new PaperButton(x, y, 70, 20,
                Component.translatable("jojo_ripples.stand_skills.reset"),
                __ -> PacketDistributor.sendToServer(ClLearnSkillPacket.resetAll(
                        PowerClass.PLAYER_POWER, AddonPlayerPowers.SPIN.get().getId())));
        button.setTooltip(Tooltip.create(Component.translatable("jojo_ripples.note.creative_only")));
        return button;
    }

    public static Button learnAllSkillsButton(int x, int y) {
        Button button = new PaperButton(x, y, 70, 20,
                Component.translatable("jojo_ripples.stand_skills.learn_all"),
                __ -> PacketDistributor.sendToServer(ClLearnSkillPacket.learnAll(
                        PowerClass.PLAYER_POWER, AddonPlayerPowers.SPIN.get().getId())));
        button.setTooltip(Tooltip.create(Component.translatable("jojo_ripples.note.creative_only")));
        return button;
    }

    public static ConditionCheck canUnlock(SpinSkillWidget node, boolean needsTeacher) {
        Player player = Minecraft.getInstance().player;
        PlayerPowerData data = spinData();
        if (player == null || data == null) return ConditionCheck.NEGATIVE;
        return node.skill.canUnlockFromMenu(PlayerPower.get(player), data, needsTeacher);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        resetSkillsButton.visible = minecraft.player.isCreative();
        learnAllSkillsButton.visible = minecraft.player.isCreative();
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
        SpinSkillWidget hovered = hoveredNode(nodes, treeX, treeY, treeRight, treeBottom, mouseX, mouseY);
        graphics.enableScissor(treeX, treeY, treeRight, treeBottom);
        drawLinks(graphics, nodes, data, treeX, treeY, hovered);
        for (SpinSkillWidget node : nodes) {
            boolean learned = data != null && data.isSkillUnlocked(node.skill.skillName);
            node.draw(graphics, treeX + node.worldX, treeY + node.worldY, learned, canUnlock(node, false), selected.equals(node.skill.skillName));
        }
        graphics.disableScissor();
        if (hovered != null && data instanceof SpinData spin) hovered.renderTooltip(graphics, font, spin, canUnlock(hovered, false), mouseX, mouseY);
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
