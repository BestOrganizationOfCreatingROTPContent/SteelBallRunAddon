package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.MinionMountMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class MinionMountScreen extends AbstractContainerScreen<MinionMountMenu> {
	private static final ResourceLocation HORSE_MENU = ResourceLocation.withDefaultNamespace("textures/gui/container/horse.png");
	private static final ResourceLocation CHEST_SLOTS = ResourceLocation.withDefaultNamespace("container/horse/chest_slots");
	private static final ResourceLocation SADDLE_SLOT = ResourceLocation.withDefaultNamespace("container/horse/saddle_slot");
	private float _xMouse;
	private float _yMouse;

	public MinionMountScreen(MinionMountMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		_xMouse = mouseX;
		_yMouse = mouseY;
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(HORSE_MENU, leftPos, topPos, 0, 0, imageWidth, imageHeight);
		if (menu.columns > 0) {
			graphics.blitSprite(CHEST_SLOTS, 90, 54, 0, 0, leftPos + 79, topPos + 17, menu.columns * 18, 54);
		}
		graphics.blitSprite(SADDLE_SLOT, leftPos + 7, topPos + 17, 18, 18);
		graphics.blitSprite(CHEST_SLOTS, 90, 54, 0, 0, leftPos + 7, topPos + 35, 18, 18);
		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 18, leftPos + 78, topPos + 70, 26, 0.25F, _xMouse, _yMouse, menu.minion);
	}
}
