package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TotBEvents {
    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        TotBUtil.getDisguiseName(event.getEntity())
                .ifPresent(name -> event.setDisplayname(Component.literal(name)));
    }

    @SubscribeEvent
    public static void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        TotBUtil.getDisguiseName(event.getEntity())
                .ifPresent(name -> event.setDisplayName(Component.literal(name)));
    }
}