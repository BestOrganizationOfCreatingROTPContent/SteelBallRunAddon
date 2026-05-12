package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import net.minecraft.network.chat.Component;

import static com.github.standobyte.jojo.client.ui.screen_jojomenu.JojoMenuTabs.CATEGORY_STORY;

public class SBRMenuTabs {
    public static void initDefaults() {}

    public static final Tab CORPSE_TAB = new Tab(CATEGORY_STORY)
            .withName(Component.translatable(RipplesAddon.MOD_ID + ".menu.player.corpse"))
            .withScreen(tab -> new CorpseScreen(Component.empty(), tab.getCategory(), tab))
            .withIcon(new GuiIcon(RipplesAddon.resLoc("textures/gui/corpse.png"), 16, 16));
}
