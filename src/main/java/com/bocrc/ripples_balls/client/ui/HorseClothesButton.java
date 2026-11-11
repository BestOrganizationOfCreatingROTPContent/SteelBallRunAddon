package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesSlot;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import com.github.standobyte.jojo.client.ui.screen_widgets.ImageButton2;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.client.ui.AddClothesButton;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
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
    public static final ResourceLocation HORSE_MENU_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/horse.png");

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
                Tooltip.create(Component.translatable("ripples_balls.menu.mount.clothes"))) {
            @Override
            public boolean isFocused() {
                return false;
            }
        });
    }

    @SubscribeEvent
    public static void renderClothesSlots(ContainerScreenEvent.Render.Background event) {
        if (event.getContainerScreen() instanceof HorseInventoryScreen screen) {
            renderClothesSlots(event.getGuiGraphics(), screen, screen.horse);
        }
    }

    public static void renderClothesSlots(GuiGraphics graphics, AbstractContainerScreen<?> screen, Mob mount) {
        if (getShownClothesSet(screen.getMenu(), mount) != null) {
            graphics.blit(HORSE_MENU_TEXTURE, screen.getGuiLeft(), screen.getGuiTop() - 12, 0, 0, screen.getXSize(), 16);
        }
        if (screen.getMenu().slots.stream().anyMatch(slot -> slot instanceof HorseClothesSlot clothesSlot && clothesSlot.shown)) {
            graphics.blit(HORSE_MENU_TEXTURE, screen.getGuiLeft() + 79, screen.getGuiTop() + 17, 79, 17, 90, 54);
        }
        for (Slot slot : screen.getMenu().slots) {
            if (!(slot instanceof HorseClothesSlot clothesSlot) || !clothesSlot.shown) continue;
            int x = screen.getGuiLeft() + slot.x;
            int y = screen.getGuiTop() + slot.y;
            graphics.blitSprite(SLOTS_SPRITE, 90, 54, 0, 0, x - 1, y - 1, 18, 18);
            Font font = Minecraft.getInstance().font;
            if (clothesSlot.type == null) {
                Component label = Component.translatable("ripples_balls.menu.mount.clothes.plate");
                graphics.drawString(font, label, x - 3 - font.width(label), y + 4, 0x404040, false);
            }
            else {
                graphics.drawString(font, Component.translatable("ripples_balls.menu.mount.clothes." + clothesSlot.type.getSerializedName()), x + 20, y + 4, 0x404040, false);
            }
        }
    }

    @SubscribeEvent
    public static void renderCharacterName(ContainerScreenEvent.Render.Foreground event) {
        if (event.getContainerScreen() instanceof HorseInventoryScreen screen) {
            renderCharacterName(event.getGuiGraphics(), screen, screen.horse);
        }
    }

    public static void renderCharacterName(GuiGraphics graphics, AbstractContainerScreen<?> screen, Mob mount) {
        Holder<ClothesSet> clothesSet = getShownClothesSet(screen.getMenu(), mount);
        if (clothesSet == null) return;

        MutableComponent characterName = clothesSet.value().getCharacter().value().getName(true).copy();
        clothesSet.value().getStoryPart().ifPresent(storyPart -> characterName.append(storyPart.value().getPartIconAsText()));
        Component text = Component.translatable("jojo_ripples.menu.player.clothes.cur_character", characterName);
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, text, (screen.getXSize() - font.width(text)) / 2, -6, 0x404040, false);
    }

    private static Holder<ClothesSet> getShownClothesSet(AbstractContainerMenu menu, Mob mount) {
        Holder<ClothesSet> clothesSet = null;
        for (Slot slot : menu.slots) {
            if (!(slot instanceof HorseClothesSlot) || !slot.getItem().has(ModItemDataComponents.CLOTHES_PIECE)) continue;
            Holder<ClothesSet> pieceSet = slot.getItem().get(ModItemDataComponents.CLOTHES_PIECE).getClothesSet();
            if (HorseClothesLayer.getCoat(mount, pieceSet) == null) continue;
            if (clothesSet != null && !clothesSet.value().getCharacter().is(pieceSet.value().getCharacter())) return null;
            clothesSet = pieceSet;
        }
        return clothesSet != null ? clothesSet : HorseClothesLayer.getClothesSetByName(mount);
    }
}