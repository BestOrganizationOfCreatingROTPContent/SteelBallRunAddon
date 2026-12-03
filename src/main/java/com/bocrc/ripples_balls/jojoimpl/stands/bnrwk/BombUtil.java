package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber
public class BombUtil {

    public static int maxTicksBeforeExplosion = 20;

    public static int maxTickBeforeJump = 100;

    public static void plantBombOn(LivingEntity bombOwner, LivingEntity livingTarget){
        if (bombOwner != null && !bombOwner.level().isClientSide()) {
            StandPower power = StandPower.get(bombOwner);
            StandEffectInstance bombInstance = (new BNRWKBombEffect(AddonStandEffects.EFFECT_BNRWK_BOMB.get(), maxTickBeforeJump)).withTarget(livingTarget).withStand(power);
            power.userStandEffects.addEffect(bombInstance);
        }
    }
    public static void spawnBomb(Level level, Vec3 position, LivingEntity owner, int ticksBeforeExplosion, Entity plantedOn) {
        if (level.isClientSide()) return;
        BNRWKBombEntity bombEntity = new BNRWKBombEntity(level, ticksBeforeExplosion, owner);
        bombEntity.plantedOn = plantedOn;
        bombEntity.plantedPos = position;
        if (position != null) bombEntity.moveTo(position);
        bombJump(level, bombEntity);
        level.addFreshEntity(bombEntity);
    }

    public static void spawnStaticBomb(Level level, Vec3 position, LivingEntity owner, int ticksBeforeExplosion, Direction jumpDirection) {
        if (level.isClientSide()) return;
        BNRWKBombEntity bombEntity = new BNRWKBombEntity(level, ticksBeforeExplosion, owner);
        bombEntity.setJumpDirection(jumpDirection);
        bombEntity.setNoGravity(true);
        if (position != null) bombEntity.moveTo(position);
        level.addFreshEntity(bombEntity);
    }

    public static void spawnFloatingBomb(Level level, Vec3 position, Vec3 speed, LivingEntity owner, int ticksBeforeExplosion) {
        if (level.isClientSide()) return;
        BNRWKBombEntity bombEntity = new BNRWKBombEntity(level, ticksBeforeExplosion, owner);
        bombEntity.setFloating();
        bombEntity.moveTo(position);
        bombEntity.setDeltaMovement(speed);
        level.addFreshEntity(bombEntity);
    }

    public static void bombJump(Level level, BNRWKBombEntity bombEntity){
        Vec3 jumpVec = new Vec3(bombEntity.getJumpDirection().step()).scale(0.25).add(level.random.nextDouble() * 0.2 - 0.1, level.random.nextDouble() * 0.2 - 0.1, level.random.nextDouble() * 0.2 - 0.1);
        bombEntity.setDeltaMovement(jumpVec);
        level.playSound(null, bombEntity.getX(), bombEntity.getY(), bombEntity.getZ(), AddonSoundEvents.BNRWK_BOMB_POP.get(), SoundSource.PLAYERS, 1, 0.9F + level.random.nextFloat() * 0.2F);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) BNRWKItemBombComponent.tick(server);
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event){
        ItemStack stack = event.getItemStack();
        if (stack.has(AddonItemComponents.BNRWK_BOMBS.get())){
            event.getToolTip().add(Component.translatable("tooltip." + RipplesAddon.MOD_ID + ".has_bombs").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

}
