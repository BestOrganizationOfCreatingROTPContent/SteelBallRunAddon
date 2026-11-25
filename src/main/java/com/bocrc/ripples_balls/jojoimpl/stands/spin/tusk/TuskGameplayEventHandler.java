package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.InfiniteRotationBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber
public class TuskGameplayEventHandler {
    @SubscribeEvent
    public static void returnArmOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (WormholeEntity.armOf(event.getEntity()) != null) {
            WormholeEntity.armOf(event.getEntity()).discard();
        }
    }
    @SubscribeEvent
    public static void keepStandAtTarget(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof StandEntity && !event.getEntity().level().isClientSide()
                && ((StandEntity) event.getEntity()).getCurStandAction() instanceof InfiniteRotationBarrageAbility.InfiniteRotationBarrage) {
            ((InfiniteRotationBarrageAbility.InfiniteRotationBarrage) ((StandEntity) event.getEntity()).getCurStandAction()).placeStand((StandEntity) event.getEntity());
        }
    }
}
