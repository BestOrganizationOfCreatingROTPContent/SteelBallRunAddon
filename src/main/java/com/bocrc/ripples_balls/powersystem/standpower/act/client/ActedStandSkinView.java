package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.client.gui.GuiGraphics;

public class ActedStandSkinView extends StandSkinsScreen.SkinView {
    public int act;
    public int maxAct;

    public ActedStandSkinView(StandType standType, StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        super(standType, skin, screen, x, y, standY, row, column, isBottomRow);
        maxAct = ((ActedStandType) standType).getMaxAct();
        act = Math.min(Math.max(ClientActCache.clientAct(), 0), maxAct);
    }

    @Override
    public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered, float posX, float posY, float scale, float scaleZoom, float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
        int prevAct = ClientActCache.act;
        ClientActCache.act = act;
        super.renderStand(gui, mouseX, mouseY, ticks, isHovered, posX, posY, scale, scaleZoom, yRot, xRot, xOffsetRatio, yOffsetRatio);
        ClientActCache.act = prevAct;
    }


    public int getLeftCornerY() {
        int bottom = row == 0 ? (column == 0 ? 86 : column == 1 ? 91 : 96) : row % 2 == 1 ? (isBottomRow ? (column == 0 ? 100 : column == 1 ? 95 : 90) : (column == 0 ? 106 : column == 1 ? 99 : 92)) : isBottomRow ? (column == 0 ? 88 : column == 1 ? 90 : 92) : (column == 0 ? 88 : column == 1 ? 95 : 102);
        return y + bottom - 14;
    }

    public int getRightCornerY() {
        int bottom = row == 0 ? (column == 0 ? 90 : column == 1 ? 95 : 100) : row % 2 == 1 ? (isBottomRow ? (column == 0 ? 100 : column == 1 ? 95 : 90) : (column == 0 ? 104 : column == 1 ? 97 : 90)) : isBottomRow ? (column == 0 ? 88 : column == 1 ? 90 : 92) : (column == 0 ? 92 : column == 1 ? 99 : 106);
        return y + bottom - 14;
    }

}
