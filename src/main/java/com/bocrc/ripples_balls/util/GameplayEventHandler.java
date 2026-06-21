package com.bocrc.ripples_balls.util;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class GameplayEventHandler {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeathDrops(LivingDropsEvent event) {
        dropCorpseParts(event);
    }

    private static void dropCorpseParts(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                if (!CorpseData.get(player).getInventory().isEmpty()) {
                    CorpseData.get(player).getInventory().forEach((slot, item) -> {
                        event.getDrops().add(new ItemEntity(
                                event.getEntity().level(),
                                player.position().x(),
                                player.position().y(),
                                player.position().z(),
                                item));
                        CorpseData.get(player).getInventory().clearPart(slot);
                    });
                }
            }
        }
    }
}
