package com.bocrc.ripples_balls.jojoimpl.stands.mandom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.BlockData;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class MandomEvents {
    public static final Map<Entity, Integer> TEMP_ENTITY_DATA = new ConcurrentHashMap<>(); // entity + tick count
    public static final Map<BlockData, Integer> TEMP_BLOCK_DATA = new ConcurrentHashMap<>(); // block + tick count

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        TEMP_ENTITY_DATA.remove(event.getEntity());
        event.getEntity().getData(AddonDataAttachmentTypes.REWIND.get()); // ahh
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityRemove(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        onRemoversEvents(entity);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityDie(LivingDeathEvent event) {
        Entity entity = event.getEntity();
        onRemoversEvents(entity);
    }

    private static void onRemoversEvents(Entity entity) {
        if (!entity.level().isClientSide() && !TEMP_ENTITY_DATA.containsKey(entity) && entity.level().getServer() != null) {
            TEMP_ENTITY_DATA.putIfAbsent(entity, entity.level().getServer().getTickCount());
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        int currentTick = event.getServer().getTickCount();

        TEMP_ENTITY_DATA.entrySet().removeIf(entry -> {
            int startTick = entry.getValue();
            return currentTick - startTick >= 120; // todo: configurable
        });

        TEMP_BLOCK_DATA.entrySet().removeIf(entry -> {
            int startTick = entry.getValue();
            return currentTick - startTick >= 120; // todo: configurable
        });
    }
}