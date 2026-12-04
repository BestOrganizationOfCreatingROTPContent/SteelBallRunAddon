package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonItemsCreativeTab;
import com.bocrc.ripples_balls.network.toClient.RefreshAddonTabPacket;
import com.github.standobyte.jojo.config.client.ClientModSettingsScreen;
import com.github.standobyte.jojo.config.client.ConfigGuiHelper;
import com.github.standobyte.jojo.core.JojoMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpoilerWarningScreen {
    @SubscribeEvent
    public static void onTitleScreen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof TitleScreen titleScreen && !RipplesAddon.config.getClient().spoilerWarningShown.get()) {
            event.setNewScreen(new ConfirmScreen(enable -> {
                RipplesAddon.config.getClient().spoilerWarningShown.set(true);
                RipplesAddon.config.saveClient();
                RipplesAddon.config.getCommon().enableSpoilerStands.setWithCallback(enable, null);
                RipplesAddon.config.saveCommon();
                Minecraft.getInstance().setScreen(titleScreen);
            },
                    ConfigGuiHelper.prependIcon(Component.translatable("ripples_balls.spoiler_warning.title"), JojoMod.resLoc("textures/gui/sprites/warning.png")),
                    Component.translatable("ripples_balls.spoiler_warning.desc"),
                    ConfigGuiHelper.prependIcon(Component.translatable("ripples_balls.spoiler_warning.yes"), JojoMod.resLoc("textures/gui/sprites/widget/visibility_toggle_on_hovered.png")),
                    ConfigGuiHelper.prependIcon(Component.translatable("ripples_balls.spoiler_warning.no"), JojoMod.resLoc("textures/gui/sprites/widget/visibility_toggle_off_hovered.png"))));
        }
    }

    @SubscribeEvent
    public static void onCreativeTabWarningClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen screen && event.getButton() == 0 && AddonItems.ADDON_TAB.get().spoilerWarningHovered) {
            AddonItems.ADDON_TAB.get().spoilerWarningHovered = false;
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            mc.setScreen(new ClientModSettingsScreen(screen, RipplesAddon.MOD_ID, ClientModSettingsScreen.ConfigTabType.COMMON));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCreativeTabDevStandsClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen && event.getButton() == 0 && AddonItems.ADDON_TAB.get().devStandsToggleHovered) {
            AddonItemsCreativeTab.showDevStands = !AddonItemsCreativeTab.showDevStands;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            RefreshAddonTabPacket.refreshTab();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCreativeOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof CreativeModeInventoryScreen && RefreshAddonTabPacket.tabOutdated) {
            RefreshAddonTabPacket.rebuildTab();
        }
    }

    @SubscribeEvent
    public static void onCreativeClosed(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen) {
            AddonItems.ADDON_TAB.get().spoilerWarningHovered = false;
            AddonItems.ADDON_TAB.get().devStandsToggleHovered = false;
        }
    }
}
