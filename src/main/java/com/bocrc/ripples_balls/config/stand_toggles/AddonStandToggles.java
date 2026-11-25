package com.bocrc.ripples_balls.config.stand_toggles;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.client.input.VanillaKeybinds;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.config.core.ModConfigType;
import com.github.standobyte.jojo.config.stand_toggles.StandToggleKeyMapping;
import com.github.standobyte.jojo.config.stand_toggles.StandTogglesHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class AddonStandToggles {
    public static StandToggleKeyMapping standToggle_totbMagnifyProjectiles;

    public static TotBClientStandToggle totbMagnifyProjectiles;

    public static void makeToggles() {
        var client = RipplesAddon.config.getClient();
        var broadcastClient = RipplesAddon.config.getPlayerBroadcast(Minecraft.getInstance().player);
        var common = RipplesAddon.config.getCommon();

        totbMagnifyProjectiles = new TotBClientStandToggle(RipplesAddon.config,
                broadcastClient.totbMagnifyProjectiles, null,
                ModConfigType.CLIENT_BROADCAST,
                client.toggleVisible_totbMagnifyProjectiles,
                () -> standToggle_totbMagnifyProjectiles,
                new GuiIcon(toIconPath("totb_projectile_magnets"), 16, 16), null,
                Component.translatable("ripples_balls.stand_toggles.totb_projectile_magnets"));
        StandTogglesHandler.addToggle(totbMagnifyProjectiles);
    }

    public static void makeKeyBindings() {
        standToggle_totbMagnifyProjectiles = new StandToggleKeyMapping(
                RipplesAddon.MOD_ID + ".stand_toggle.totb_magnify_projectiles",
                () -> totbMagnifyProjectiles,
                InputConstants.UNKNOWN, VanillaKeybinds.MAIN_CATEGORY);
    }

    private static ResourceLocation toIconPath(String fileName) {
        return RipplesAddon.resLoc("textures/gui/sprites/settings/" + fileName + ".png");
    }
}
