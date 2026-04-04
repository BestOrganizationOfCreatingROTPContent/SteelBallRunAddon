package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.powersystem.PowerClass;
import net.minecraft.network.chat.Component;

public class RipplesBallsTabs {

    public static void initDefaults() {}

    public static final TabCategory CATEGORY_SPIN = new TabCategory(PowerClass.PLAYER_POWER, AddonPlayerPowers.SPIN)
            .withName(Component.translatable("power." + RipplesAddon.MOD_ID + ".spin"))
            .withIcon(PowerHud.getPowerIcon(AddonPlayerPowers.SPIN));

    public static final Tab SPIN_INTRODUCTION = new Tab(CATEGORY_SPIN)
            .withName(Component.translatable(RipplesAddon.MOD_ID + ".spin.introduction"));

    public static final Tab SPIN_SKILLS = new Tab(CATEGORY_SPIN)
            .withName(Component.translatable(RipplesAddon.MOD_ID + ".spin.skills"));
}
