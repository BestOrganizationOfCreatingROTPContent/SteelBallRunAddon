package com.bocrc.ripples_balls.jojoimpl.stands.mandom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindContext;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class MandomEvents {
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), false);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityRemove(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityDie(LivingDeathEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).captureEntitySnapshot(serverLevel, event.getEntity(), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemToss(ItemTossEvent event) {
        if (!(event.getPlayer().level() instanceof ServerLevel serverLevel)) {
            return;
        }

        RewindContext context = RewindContext.get(serverLevel);
        context.captureEntitySnapshot(serverLevel, event.getPlayer(), false);
        context.captureEntitySnapshot(serverLevel, event.getEntity(), false);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        if (!(event.getPlayer().level() instanceof ServerLevel serverLevel)) {
            return;
        }

        RewindContext context = RewindContext.get(serverLevel);
        context.captureEntitySnapshot(serverLevel, event.getPlayer(), false);
        context.captureEntitySnapshot(serverLevel, event.getItemEntity(), event.getCurrentStack().isEmpty());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onContainerInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).onContainerInteract(serverLevel, event.getEntity(), event.getPos());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            RewindContext.get(serverLevel).onContainerClose(serverLevel, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        int currentTick = event.getServer().getTickCount();
        for (ServerLevel level : event.getServer().getAllLevels()) {
            RewindContext context = RewindContext.get(level);
            List<ServerPlayer> mandomUsers = level.players().stream()
                    .filter(MandomEvents::hasMandom)
                    .toList();

            context.updateTracking(mandomUsers, RewindContext.DEFAULT_RADIUS);
            if (currentTick % RewindContext.ENTITY_SNAPSHOT_INTERVAL == 0) {
                context.captureTrackedEntities(level, mandomUsers);
            }
            context.prune(currentTick);
        }
    }

    private static boolean hasMandom(Player player) {
        StandPower standPower = StandPower.get(player);
        return standPower != null
                && standPower.hasPower()
                && standPower.getPowerType() == AddonStands.MANDOM.get();
    }
}