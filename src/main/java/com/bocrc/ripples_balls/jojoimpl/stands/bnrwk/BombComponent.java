package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.entityattachment.SynchronizableEntityData;
import com.github.standobyte.jojo.entityattachment.TickingEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class BombComponent implements TickingEntityData, SynchronizableEntityData {
    private final LivingEntity thisEntity;
//    private List<LivingEntity> bombOwners = new ArrayList<>();
    private List<Bomb> bombs = new ArrayList<>();

    public BombComponent(LivingEntity entity) {
        this.thisEntity = entity;
    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {

    }
    @Override
    public void tick() {

    }

//    public static void miBombaclate(LivingEntity bombTarget, boolean hasDamaged){
//        BombComponent bomb = bombTarget.getData(AddonDataAttachmentTypes.BOMB.get());
//        if (hasDamaged && !bomb.bombOwners.isEmpty()){
//            while (bomb.bombOwners.iterator().hasNext()){
//                LivingEntity bombOwner = bomb.bombOwners.getFirst();
//                if (bombOwner != null &&  bombOwner.isAlive()){
//                    BNRWKExplosion explosion = new BNRWKExplosion(bombOwner.level(),
//                            bombOwner,
//                            null,
//                            bombTarget.position().add(0, 0.5F * bombTarget.getBbHeight(), 0),
//                            1,
//                            false,
//                            Explosion.BlockInteraction.KEEP);
//                    explosion.explode();
//                }
//                bomb.bombOwners.removeFirst();
//            }
//        }
//    }
//
//    @SubscribeEvent
//    public static void onLivingDamage(LivingIncomingDamageEvent event) {
//        LivingEntity bombTarget = event.getEntity();
//        miBombaclate(bombTarget, event.getAmount() > 0);
//        if (event.getSource().getEntity() instanceof LivingEntity attackerBombTarget){
//            miBombaclate(attackerBombTarget, event.getAmount() > 0);
//        }
//    }
//
//    @SubscribeEvent
//    public static void onInteract(PlayerInteractEvent event) {
//        LivingEntity bombTarget = event.getEntity();
//        miBombaclate(bombTarget, true);
//    }

    public record Bomb(LivingEntity owner, int ticksLeft){
        
    }
}
