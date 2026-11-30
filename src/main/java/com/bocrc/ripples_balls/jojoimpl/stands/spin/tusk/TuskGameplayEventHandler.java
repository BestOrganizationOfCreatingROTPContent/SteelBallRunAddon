package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.InfiniteRotationBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.SpaceDistortionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber
public class TuskGameplayEventHandler {
    @SubscribeEvent
    public static void closeHolesOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        for (WormholeEntity wormhole : WormholeEntity.holesOf(event.getEntity())) {
            wormhole.discard();
        }
    }

    @SubscribeEvent
    public static void keepStandAtTarget(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof StandEntity && !event.getEntity().level().isClientSide()
                && ((StandEntity) event.getEntity()).getCurStandAction() instanceof InfiniteRotationBarrageAbility.InfiniteRotationBarrage) {
            ((InfiniteRotationBarrageAbility.InfiniteRotationBarrage) ((StandEntity) event.getEntity()).getCurStandAction()).placeStand((StandEntity) event.getEntity());
        }
    }

    @SubscribeEvent
    public static void restoreRemovedBlocks(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && !SpaceDistortionAbility.removedBlocks.isEmpty()) {
            SpaceDistortionAbility.restoreBlocks(level);
        }
    }

    @SubscribeEvent
    public static void restoreRemovedBlocksOnStop(ServerStoppingEvent event) {
        SpaceDistortionAbility.restoreAll(event.getServer());
    }
}
