package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.powersystem.unlockableskill.ClLearnSkillPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.SpinClientUtil.spinData;
import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinMenuScreen.*;
import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinSkillsScreen.*;

public class SpinMasterScreen extends Screen {

    public static final int DEFAULT_WIDTH = 230;
    public static final int DEFAULT_HEIGHT = 227;

    public final SpinMaster master;

    public SpinMasterScreen(SpinMaster master) {
        super(Component.empty());
        this.master = master;
    }

    @Override
    public void tick() {
        if (!master.isAlive() || master.distanceTo(minecraft.player) > 8) {
            onClose();
        }
    }

    protected String selected = "charge_spin";

    public int getWindowX(Screen screen) { return (screen.width  - DEFAULT_WIDTH) / 2; }
    public int getWindowY(Screen screen) { return (screen.height - DEFAULT_HEIGHT) / 2; }
    public int getWindowWidth() { return DEFAULT_WIDTH; }
    public int getWindowHeight() { return DEFAULT_HEIGHT; }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderScreen(guiGraphics, mouseX, mouseY);
    }

    protected void renderScreen(GuiGraphics graphics, int mouseX, int mouseY) {
        renderPaper(graphics);
        heading(graphics, master.getName(), "ripples_balls.spin.menu.skills.subtitle");
        int x = getWindowX(this), y = getWindowY(this);
        int treeX = x + 13, treeY = y + 47, treeRight = x + 217, treeBottom = y + 212;
        graphics.fill(treeX, treeY, treeRight, treeBottom, 0x44B8A887);

        PlayerPowerData data = spinData();
        List<SpinSkillWidget> nodes = widgets(data);
        graphics.enableScissor(treeX, treeY, treeRight, treeBottom);
        for (SpinSkillWidget node : nodes) {
            for (String prerequisite : node.skill.prerequisiteSkills) {
                SpinSkillsScreen.Point from = POSITIONS.get(prerequisite);
                if (from == null) continue;
                int x1 = treeX + from.x() + 13, y1 = treeY + from.y() + 13;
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
            boolean available = data != null && master.teaches(node.skill.skillName) && node.skill.prerequisiteSkills.stream().allMatch(data::isSkillUnlocked);
            node.draw(graphics, nodeX, nodeY, learned, available, selected.equals(node.skill.skillName));
            if (mouseX >= treeX && mouseX < treeRight && mouseY >= treeY && mouseY < treeBottom
                    && node.contains(mouseX, mouseY, nodeX, nodeY)) hovered = node;
        }
        graphics.disableScissor();
        boolean altHeld = InputHandler.getInstance().getCurModifier() == KeyModifier.ALT;
        if (hovered != null) {
            List<Component> lines = hovered.skillDetails(spinData(), altHeld);
            if (!master.teaches(hovered.skill.skillName) && !data.isSkillUnlocked(hovered.skill.skillName)) {
                lines.add(1, Component.translatable("ripples_balls.spin.menu.not_taught").withColor(MUTED));
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    protected void heading(GuiGraphics graphics, Component title, String subtitle) {
        int x = getWindowX(this);
        int y = getWindowY(this);
        drawCenteredString(graphics, Minecraft.getInstance().font, title, x + 115, y + 14, INK, false);
        drawCenteredString(graphics, Minecraft.getInstance().font, Component.translatable(subtitle), x + 115, y + 27, MUTED, false);
        graphics.fill(x, y + 39, x + 230, y + 40, 0xFFB8A887);
    }

    protected void renderPaper(GuiGraphics graphics) {
        int width = getWindowWidth();
        int height = getWindowHeight();
        BlitFloat.blit(graphics.pose(), Minecraft.getInstance(), PAPER,
                getWindowX(this), getWindowY(this), width, height, 0,
                0, 0, width, height, 256, 256,
                BlitFloat.NO_TINT);
    }



    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && inTree(mouseX, mouseY)) {
            for (SpinSkillWidget node : widgets(spinData())) {
                if (node.contains((int) mouseX, (int) mouseY,
                        getWindowX(this) + 13 + node.worldX,
                        getWindowY(this) + 47 + node.worldY )) {
                    if (selected.equals(node.skill.skillName) && master.teaches(selected) && spinData().getSpinMastery() >= node.skill.spinMasteryToUnlock) {
                        PacketDistributor.sendToServer(ClLearnSkillPacket.learnSkill(
                                PowerClass.PLAYER_POWER, AddonPlayerPowers.SPIN.get().getId(), selected));
                    }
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
