package com.bocrc.ripples_balls.jojoimpl.stands.hey_ya;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Collection;
import java.util.function.Supplier;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class HeyYaEvents {
    private static final int invulnTicks = 20;
    private static final int saveCooldownTicks = 20 * 5 * 60; // 5m

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        tickAttachment(player, AddonDataAttachmentTypes.HEY_YA_INVULN);
        tickAttachment(player, AddonDataAttachmentTypes.HEY_YA_SAVE_COOLDOWN);
    }

    private static void tickAttachment(Player player, Supplier<AttachmentType<Integer>> type) {
        if (!player.hasData(type)) return;
        int value = player.getData(type);
        if (value > 0) player.setData(type, value - 1);
    }

    @SubscribeEvent
    public static void onLethalDamage(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!hasHeyYa(entity)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        float health = entity.getHealth();
        if (event.getNewDamage() < health) return;
        if (entity.getData(AddonDataAttachmentTypes.HEY_YA_SAVE_COOLDOWN) > 0) return;

        event.setNewDamage(Math.max(0f, health - 1.0f));
        entity.setData(AddonDataAttachmentTypes.HEY_YA_INVULN, invulnTicks);
        entity.setData(AddonDataAttachmentTypes.HEY_YA_SAVE_COOLDOWN, saveCooldownTicks);

        if (entity.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    30, 0.3, 0.4, 0.3, 0.35);
        }
        JojoModUtil.sendOverlayMsg(entity, Component.translatable("ripples_balls.hey_ya.save"));
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.hasData(AddonDataAttachmentTypes.HEY_YA_INVULN)) return;
        if (entity.getData(AddonDataAttachmentTypes.HEY_YA_INVULN) <= 0) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMobDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) return;
        if (!(event.getSource().getEntity() instanceof Player killer)) return;
        if (!hasHeyYa(killer)) return;
        boostDrops(event.getDrops(), killer.getRandom(), 0.6f, 2, false);
    }

    @SubscribeEvent
    public static void onMobXp(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null || !hasHeyYa(player)) return;
        event.setDroppedExperience(boostXp(event.getDroppedExperience(), player.getRandom()));
    }

    @SubscribeEvent
    public static void onOreDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player breaker)) return;
        if (!hasHeyYa(breaker)) return;
        if (!event.getState().is(Tags.Blocks.ORES)) return;
        boostDrops(event.getDrops(), breaker.getRandom(), 0.7f, 2, true);
        event.setDroppedExperience(boostXp(event.getDroppedExperience(), breaker.getRandom()));
    }

    private static void boostDrops(Collection<ItemEntity> drops, RandomSource random,
                                   float chance, int maxBonus, boolean skipBlockItems) {
        for (ItemEntity itemEntity : drops) {
            ItemStack stack = itemEntity.getItem();
            if (stack.isEmpty()) continue;
            if (skipBlockItems && stack.getItem() instanceof BlockItem) continue;
            if (random.nextFloat() >= chance) continue;
            int headroom = stack.getMaxStackSize() - stack.getCount();
            if (headroom <= 0) continue;
            stack.grow(Math.min(1 + random.nextInt(maxBonus), headroom));
        }
    }

    private static int boostXp(int xp, RandomSource random) {
        if (xp <= 0 || random.nextFloat() >= 0.6f) return xp;
        return xp * (2 + random.nextInt(Math.max(1, 3 - 1)));
    }

    private static boolean hasHeyYa(LivingEntity entity) {
        StandPower standPower = StandPower.get(entity);
        return standPower != null
                && standPower.hasPower()
                && standPower.getPowerType() == AddonStands.HEY_YA.get();
    }
}
