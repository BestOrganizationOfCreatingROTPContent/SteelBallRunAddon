package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber
public class BombUtil {

    public static int maxTicksBeforeExplosion = 40;

    public static int maxTickBeforeJump = 100;

    public static void plantBombOn(LivingEntity bombOwner, LivingEntity livingTarget){
        if (bombOwner != null && !bombOwner.level().isClientSide()) {
            StandPower power = StandPower.get(bombOwner);
            StandEffectInstance bombInstance = (new BNRWKBombEffect(AddonStandEffects.EFFECT_BNRWK_BOMB.get(), maxTickBeforeJump)).withTarget(livingTarget).withStand(power);
            power.userStandEffects.addEffect(bombInstance);
        }
    }
    public static void spawnBomb(Level level, Vec3 position, LivingEntity owner, int ticksBeforeExplosion) {
        if (level.isClientSide()) return;
        BNRWKBombEntity bombEntity = new BNRWKBombEntity(level, ticksBeforeExplosion, owner);
        if (position != null) bombEntity.moveTo(position);
        bombJump(level, bombEntity);
        level.addFreshEntity(bombEntity);
    }

    public static void spawnStaticBomb(Level level, Vec3 position, LivingEntity owner, int ticksBeforeExplosion) {
        if (level.isClientSide()) return;
        BNRWKBombEntity bombEntity = new BNRWKBombEntity(level, ticksBeforeExplosion, owner);
        bombEntity.setNoGravity(true);
        if (position != null) bombEntity.moveTo(position);
        level.addFreshEntity(bombEntity);
    }

    public static void bombJump(Level level, BNRWKBombEntity bombEntity){
        bombEntity.addDeltaMovement(new Vec3(level.random.nextDouble() * 0.2 - 0.1, 0.2, level.random.nextDouble() * 0.2 - 0.1));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) BNRWKItemBombComponent.tick(server);
    }

}
