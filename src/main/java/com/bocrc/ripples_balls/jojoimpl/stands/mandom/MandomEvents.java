package com.bocrc.ripples_balls.jojoimpl.stands.mandom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class MandomEvents {
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (RewindContext.get(serverLevel).blocksJoin(event.getEntity())) {
                event.setCanceled(true);
            } else {
                RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), false);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityRemove(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityDie(LivingDeathEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemToss(ItemTossEvent event) {
        if (!event.getPlayer().level().isClientSide) {
            RewindContext.get((ServerLevel) event.getPlayer().level()).captureEntitySnapshot((ServerLevel) event.getPlayer().level(), event.getPlayer(), false);
            RewindContext.get((ServerLevel) event.getPlayer().level()).captureEntitySnapshot((ServerLevel) event.getPlayer().level(), event.getEntity(), false);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        if (!event.getPlayer().level().isClientSide) {
            ServerLevel serverLevel = (ServerLevel) event.getPlayer().level();
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getPlayer(), false);
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getItemEntity(), event.getCurrentStack().isEmpty());
            RewindContext.get(serverLevel).onEntityUsed(serverLevel, event.getPlayer(), event.getItemEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).onEntityUsed(serverLevel, event.getEntity(), event.getTarget());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onContainerInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).onContainerInteract(serverLevel, event.getEntity(), event.getPos());
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            List<ServerPlayer> mandomUsers = level.players().stream()
                    .filter(player -> StandPower.get(player) != null && StandPower.get(player).getPowerType() == AddonStands.MANDOM.get()
                        && StandPower.get(player).isSummoned())
                    .toList();

            RewindContext.get(level).updateTracking(level, mandomUsers, event.getServer().getTickCount());
            RewindContext.get(level).flushContainers(level);
            if (event.getServer().getTickCount() % 2 == 0) {
                RewindContext.get(level).captureTrackedEntities(level);
            }
            if (event.getServer().getTickCount() % 10 == 0) {
                RewindContext.get(level).scanContainers(level);
            }
            RewindContext.get(level).prune(event.getServer().getTickCount());
        }
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel && RewindContext.get(serverLevel).blocksTravel(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RewindContext.restoreOnLogin(player);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RewindContext.clearAll();
    }


}