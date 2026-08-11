package com.bocrc.ripples_balls.item.component;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber
public record DetonativeItemComponent(Optional<UUID> uuid, float explosionPower) {
    public static final Codec<DetonativeItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                UUIDUtil.CODEC.optionalFieldOf("uuid").forGetter(DetonativeItemComponent::uuid),
                Codec.FLOAT.fieldOf("explosionPower").forGetter(DetonativeItemComponent::explosionPower)
            ).apply(instance, DetonativeItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonativeItemComponent> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional), DetonativeItemComponent::uuid,
            ByteBufCodecs.FLOAT, DetonativeItemComponent::explosionPower,
        DetonativeItemComponent::new);

    public static void setExplosionPower(ItemStack stack, UUID uuid, float explosionPower) {
        stack.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(Optional.of(uuid), explosionPower));
    }

    public void explode(Entity owner, float power) {
        DamageSource source = owner.level().damageSources().explosion(null);
        var calculator = new DamageCalculator(power);

        var explosion = owner.level().explode(owner, source, calculator, owner.position(),
                explosionPower() * power, false, Level.ExplosionInteraction.TNT);
        explosion.finalizeExplosion(true);
        float selfDamage = calculator.getEntityDamageAmount(explosion, owner);
        selfDamage = owner instanceof Player? selfDamage / (2 * power * power): selfDamage;
        owner.hurt(source, selfDamage);
    }

    public void explode(Entity owner) {
        explode(owner, 1.0f);
    }

    public static class DamageCalculator extends ExplosionDamageCalculator {
        private final float power;
        public DamageCalculator(float power) {
            this.power = power;
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return 0.85f;
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            float force = explosion.radius() * explosion.radius();
            Vec3 center = explosion.center();
            double damageFactor = Math.sqrt(entity.distanceToSqr(center)) / force;
            double damage = power * (1 - damageFactor) * Explosion.getSeenPercent(center, entity);
            return (float)((damage * damage + damage) / 2.0 * 7.0 * force + 1);
        }
    }

    public void explodeAndShrink(Entity owner, ItemStack itemStack) {
        float power = owner instanceof Player p && isBeltHidden(p, itemStack)? 0.5f: 1.0f;
        explode(owner, power);
        itemStack.shrink(1);
    }

    public void explodeAndShrink(ItemEntity item) {
        explode(item);
        item.getItem().shrink(1);
    }

    @SubscribeEvent
    @SuppressWarnings("all")
    public static void onItemTooltip(ItemTooltipEvent event){
        ItemStack stack = event.getItemStack();
        if (stack.has(AddonItemComponents.DETONATIVE.get())){
            if (stack.get(AddonItemComponents.DETONATIVE).uuid().isPresent() &&
                    hasDetonatorForItem(event.getEntity(), stack.get(AddonItemComponents.DETONATIVE))) {
                event.getToolTip().add(Component.translatable(String.format("tooltip.%s.detonative_is_rigged", RipplesAddon.MOD_ID)).withStyle(ChatFormatting.DARK_RED));
            }
        }
    }

    private static boolean hasDetonatorForItem(Player player, DetonativeItemComponent detonative) {
        return player.getInventory().contains(item -> {
            var component = item.get(AddonItemComponents.DETONATOR);
            return component != null && component.uuid().isPresent() &&
                    detonative.uuid().isPresent() && component.uuid().get().equals(detonative.uuid().get());
        });
    }

    private static boolean isBeltHidden(Player player, ItemStack stack) {
        for (var item : player.getAllSlots()) {
            if (item.equals(stack))
                return false;
        }
        return true;
    }
}
