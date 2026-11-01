package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class CigaretteItem extends Item {
    public CigaretteItem(Properties properties) {
        super(properties);
    }

    public static boolean isLit(ItemStack stack) {
        return stack.has(AddonItemComponents.CIGARETTE_BURN.get());
    }

    private static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isLit(stack)) {
            if (player.getAirSupply() < 40) {
                return InteractionResultHolder.fail(stack);
            }
            player.setData(AddonDataAttachmentTypes.EXHALE_TICKS, 0);
        } else {
            if (!player.getItemInHand(otherHand(hand)).is(Items.FLINT_AND_STEEL)) {
                return InteractionResultHolder.fail(stack);
            }
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.FLINTANDSTEEL_USE, player.getSoundSource(), 1, 1.2f);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        Vec3 tip = entity.getEyePosition().add(entity.getLookAngle().scale(0.6)).add(0, -0.1, 0);
        if (!isLit(stack)) {
            if (level.isClientSide() && remainingUseDuration % 6 == 0) {
                level.addParticle(ParticleTypes.SMALL_FLAME, tip.x, tip.y, tip.z, 0, 0.01, 0);
            }
            return;
        }

        entity.setAirSupply(Math.max(entity.getAirSupply() - 5 - stack.getCount(), 0));
        if (level.isClientSide()) {
            if (remainingUseDuration % 4 == 0) {
                level.addParticle(ParticleTypes.WHITE_SMOKE, tip.x, tip.y, tip.z, 0, 0.01, 0);
            }
        } else if (entity.getAirSupply() <= 0) {
            entity.releaseUsingItem();
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (isLit(stack)) {
            startExhale(stack, level, entity, 160 - timeLeft);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (isLit(stack)) {
            startExhale(stack, level, entity, 160);
        } else if (!level.isClientSide() && entity instanceof Player player) {
            InteractionHand flintHand = otherHand(entity.getUsedItemHand());
            ItemStack flint = entity.getItemInHand(flintHand);
            if (flint.is(Items.FLINT_AND_STEEL)) {
                flint.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(flintHand));
                level.playSound(null, entity.getX(), entity.getEyeY(), entity.getZ(), SoundEvents.FLINTANDSTEEL_USE, entity.getSoundSource(), 1, 0.9f);
                if (entity.isShiftKeyDown() || stack.getCount() == 1) {
                    stack.set(AddonItemComponents.CIGARETTE_BURN.get(), 12);
                    return stack;
                }

                ItemStack rest = stack.copyWithCount(stack.getCount() - 1);
                ItemStack lit = stack.copyWithCount(1);
                lit.set(AddonItemComponents.CIGARETTE_BURN.get(), 12);
                player.setItemInHand(player.getUsedItemHand(), lit);
                if (!player.addItem(rest)) player.drop(rest, false);
                return lit;
            }
        }
        return stack;
    }

    private void startExhale(ItemStack stack, Level level, LivingEntity entity, int inhaled) {
        if (level.isClientSide() || inhaled < 5 || !(entity instanceof Player player)) return;

        float charge = inhaled * stack.getCount() / 160f;
        player.setData(AddonDataAttachmentTypes.EXHALE_TICKS, 10 + (int) (charge * 70));

        level.playSound(null, entity.getX(), entity.getEyeY(), entity.getZ(), SoundEvents.FIRE_EXTINGUISH, entity.getSoundSource(), 0.1f + Math.min(charge, 1) * 0.5f, 2 - Math.min(charge, 1));
        if (entity.getAirSupply() <= 0) {
            entity.hurt(level.damageSources().drown(), 1 + stack.getCount());
        }
        int burn = stack.get(AddonItemComponents.CIGARETTE_BURN.get()) - Math.max(Math.round(Math.min(charge, 1) * 4), 1);
        if (burn <= 0) {
            stack.setCount(0);
        } else {
            stack.set(AddonItemComponents.CIGARETTE_BURN.get(), burn);
        }
    }

    @SubscribeEvent
    public static void tickExhale(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) return;
        int ticks = player.getData(AddonDataAttachmentTypes.EXHALE_TICKS);
        if (ticks <= 0) return;

        float power = ticks / 80f;
        Vec3 look = player.getLookAngle();
        Vec3 mouth = player.getEyePosition().add(look.scale(0.3)).add(0, -0.1, 0);
        float speed = 0.08f + power * 0.3f;
        int smoke = 3 + Mth.ceil(power * 30);
        for (int i = 0; i < smoke; i++) {
            puff(level, ParticleTypes.WHITE_SMOKE, mouth, look, speed, 0.03f + power * 0.06f);
        }
        if (ticks > 20 && ticks % 2 == 0) {
            int clouds = 1 + (int) (power * 3);
            for (int i = 0; i < clouds; i++) {
                puff(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, mouth, look, speed * 0.7f, 0.04f);
            }
        }

        player.setData(AddonDataAttachmentTypes.EXHALE_TICKS, ticks - 1);
    }

    private static void puff(ServerLevel level, SimpleParticleType type, Vec3 mouth, Vec3 look, float speed, float spread) {
        Vec3 velocity = look.scale(speed * (0.6 + level.random.nextDouble() * 0.6)).offsetRandom(level.random, spread);
        level.sendParticles(type, mouth.x, mouth.y, mouth.z, 0, velocity.x, velocity.y, velocity.z, 1);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return isLit(stack) ? 160 : 25;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return isLit(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * stack.getOrDefault(AddonItemComponents.CIGARETTE_BURN.get(), 0) / 12);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xE59B46;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CUSTOM;
    }
}
