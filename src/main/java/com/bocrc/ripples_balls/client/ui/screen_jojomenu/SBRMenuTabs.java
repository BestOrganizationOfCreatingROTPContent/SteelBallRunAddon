package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinIntroductionScreen;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinSkillsScreen;
import com.bocrc.ripples_balls.network.toServer.CorpseScreenOpenPacket;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.JojoMenuTabs;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.PowerClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.github.standobyte.jojo.client.ui.screen_jojomenu.JojoMenuTabs.CATEGORY_ADVENTURE;

public class SBRMenuTabs {
    public static void initDefaults() {}

    public static final Tab CORPSE_TAB = new Tab(CATEGORY_ADVENTURE) {
        @Override
        public boolean onTabClick(Minecraft mc, Screen curScreen) {
            PacketDistributor.sendToServer(new CorpseScreenOpenPacket());
            JojoMenuTabs.onTabOpened(this);
            return true;
        }
        @Override
        public boolean isActive() {
            return super.isActive() && CorpseData.get(Minecraft.getInstance().player).hadCorpse();
        }
    }
            .withName(Component.translatable(RipplesAddon.MOD_ID + ".menu.player.corpse"))
            .withIcon(new GuiIcon(RipplesAddon.resLoc("textures/gui/corpse.png"), 16, 16));


    public static final TabCategory CATEGORY_SPIN = new TabCategory(PowerClass.PLAYER_POWER, AddonPlayerPowers.SPIN)
            .withName(Component.translatable("power." + RipplesAddon.MOD_ID + ".spin"))
            .withIcon(PowerHud.getPowerIcon(AddonPlayerPowers.SPIN));

    public static final Tab SPIN_INTRODUCTION = new Tab(CATEGORY_SPIN) 
            .withName(Component.translatable("ripples_balls.spin.introduction"))
            .withIcon(new GuiIcon(JojoMod.resLoc("textures/gui/controls.png"), 16, 16))
            .withScreen(SpinIntroductionScreen::new);

    public static final Tab SPIN_SKILLS = new Tab(CATEGORY_SPIN)
            .withName(Component.translatable(RipplesAddon.MOD_ID + ".spin.skills"))
            .withIcon(new GuiIcon(JojoMod.resLoc("textures/gui/stand_skills.png"), 16, 16))
            .withScreen(tab -> new SpinSkillsScreen(Component.empty(), tab.getCategory(), tab));

}

