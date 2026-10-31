package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesSlot;
import com.github.standobyte.jojo.client.ui.screen_widgets.ImageButton2;
import com.github.standobyte.jojo.mechanics.clothes.client.ui.AddClothesButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class HorseClothesButton {
    private static final ResourceLocation SLOTS_SPRITE = ResourceLocation.withDefaultNamespace("container/horse/chest_slots");

    @SubscribeEvent
    public static void addButton(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof HorseInventoryScreen screen)) return;
        AbstractContainerMenu menu = screen.getMenu();
        if (menu.slots.stream().noneMatch(slot -> slot instanceof HorseClothesSlot)) return;
        event.addListener(new ImageButton2(
                screen.getGuiLeft() + 8, screen.getGuiTop() + 54, 16, 16,
                AddClothesButton.BUTTON, AddClothesButton.BUTTON, AddClothesButton.BUTTON_HOVERED, AddClothesButton.BUTTON_HOVERED,
                b -> {
                    Minecraft mc = Minecraft.getInstance();
                    menu.clickMenuButton(mc.player, 0);
                    mc.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                },
                Tooltip.create(Component.translatable("ripples_balls.menu.horse.clothes"))) {
            @Override
            public boolean isFocused() {
                return false;
            }
        });
    }

    @SubscribeEvent
    public static void renderClothesSlots(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof HorseInventoryScreen screen)) return;
        GuiGraphics graphics = event.getGuiGraphics();
        for (Slot slot : screen.getMenu().slots) {
            if (!(slot instanceof HorseClothesSlot clothesSlot) || !clothesSlot.shown) continue;
            int x = screen.getGuiLeft() + slot.x;
            int y = screen.getGuiTop() + slot.y;
            graphics.blitSprite(SLOTS_SPRITE, 90, 54, 0, 0, x - 1, y - 1, 18, 18);
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("ripples_balls.menu.horse.clothes." + clothesSlot.type.getSerializedName()), x + 20, y + 4, 0x404040, false);
        }
    }
}