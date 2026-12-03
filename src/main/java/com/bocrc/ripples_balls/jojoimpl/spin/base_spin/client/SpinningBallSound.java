package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpinningBallSound extends AbstractTickableSoundInstance {
    private static final Int2ObjectMap<SpinningBallSound> SOUNDS = new Int2ObjectOpenHashMap<>();

    private final LivingEntity entity;
    private long lastTick;

    private SpinningBallSound(LivingEntity entity) {
        super(AddonSoundEvents.STEEL_BALL_SPINNING.get(), entity.getSoundSource(), entity.getRandom());
        this.entity = entity;
        lastTick = entity.level().getGameTime();
        looping = true;
        delay = 0;
        volume = 0.01F;
        x = entity.getX();
        y = entity.getY(0.5);
        z = entity.getZ();
    }

    private static float heldCharge(LivingEntity entity) {
        float charge = 0;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemSpinCharge spinCharge = entity.getItemInHand(hand).get(AddonItemComponents.SPIN_CHARGE.get());
            if (spinCharge != null && spinCharge.getMaxSpinCharge() > 0) {
                charge = Math.max(charge, spinCharge.getSpinCharge() / spinCharge.getMaxSpinCharge());
            }
        }
        return charge;
    }

    @SubscribeEvent
    public static void startSounds(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            SOUNDS.clear();
            return;
        }
        if (mc.isPaused()) return;
        SOUNDS.values().removeIf(sound -> sound.isStopped() || level.getGameTime() - sound.lastTick > 5);
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof LivingEntity living && !SOUNDS.containsKey(living.getId()) && heldCharge(living) > 0) {
                SpinningBallSound sound = new SpinningBallSound(living);
                SOUNDS.put(living.getId(), sound);
                mc.getSoundManager().play(sound);
            }
        }
    }

    @Override
    public void tick() {
        float charge = heldCharge(entity);
        if (entity.isRemoved() || charge <= 0) {
            stop();
            return;
        }
        lastTick = entity.level().getGameTime();
        x = entity.getX();
        y = entity.getY(0.5);
        z = entity.getZ();
        volume = 0.15F + charge * 0.35F;
    }
}
