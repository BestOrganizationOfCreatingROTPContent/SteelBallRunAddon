package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.CorpseScreen;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.container.CorpseMenu;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.PigClothesScreen;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.MinionMountScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class AddonContainerScreensClient {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(AddonContainers.CORPSE_INVENTORY.get(),
                (CorpseMenu menu, Inventory inventory, Component title) -> new CorpseScreen(menu, inventory, title));
        event.register(AddonContainers.PIG_CLOTHES.get(), PigClothesScreen::new);
        event.register(AddonContainers.MINION_MOUNT.get(), MinionMountScreen::new);
    }
}
