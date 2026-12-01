package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.config.client.ConfigGuiHelper;
import com.github.standobyte.jojo.core.JojoMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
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
}
