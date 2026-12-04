package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.powersystem.unlockableskill.ClLearnSkillPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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

    protected Button resetSkillsButton;
    protected Button learnAllSkillsButton;

    @Override
    protected void init() {
        int x = getWindowX(this);
        int y = getWindowY(this);
        resetSkillsButton = addRenderableWidget(resetSkillsButton(x + getWindowWidth() + 4, y + getWindowHeight() - 24));
        learnAllSkillsButton = addRenderableWidget(learnAllSkillsButton(x + getWindowWidth() + 4, y + getWindowHeight() - 48));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        resetSkillsButton.visible = minecraft.player.isCreative();
        learnAllSkillsButton.visible = minecraft.player.isCreative();
        super.render(guiGraphics, mouseX, mouseY, partialTick);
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
        SpinSkillWidget hovered = hoveredNode(nodes, treeX, treeY, treeRight, treeBottom, mouseX, mouseY);
        graphics.enableScissor(treeX, treeY, treeRight, treeBottom);
        drawLinks(graphics, nodes, data, treeX, treeY, hovered);
        for (SpinSkillWidget node : nodes) {
            boolean learned = data != null && data.isSkillUnlocked(node.skill.skillName);
            node.draw(graphics, treeX + node.worldX, treeY + node.worldY, learned, canUnlock(node, true), selected.equals(node.skill.skillName));
        }
        graphics.disableScissor();
        if (data instanceof SpinData spin) {
            renderSpinMasteryBar(graphics, x + 14, y + 214, spin);
            renderSpinMasteryTooltip(graphics, x + 14, y + 214, spin, mouseX, mouseY);
        }
        if (hovered != null && data instanceof SpinData spin) hovered.renderTooltip(graphics, font, spin, canUnlock(hovered, true), mouseX, mouseY);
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
