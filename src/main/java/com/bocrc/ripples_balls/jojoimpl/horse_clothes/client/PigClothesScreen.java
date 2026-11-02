package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.client.ui.HorseClothesButton;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.PigClothesMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class PigClothesScreen extends AbstractContainerScreen<PigClothesMenu> {
    private float xMouse;
    private float yMouse;

    public PigClothesScreen(PigClothesMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        xMouse = mouseX;
        yMouse = mouseY;
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(HorseClothesButton.HORSE_MENU_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        HorseClothesButton.renderClothesSlots(graphics, this, menu.pig);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 18, leftPos + 78, topPos + 70, 26, 0.25F, xMouse, yMouse, menu.pig);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        HorseClothesButton.renderCharacterName(graphics, this, menu.pig);
    }
}
