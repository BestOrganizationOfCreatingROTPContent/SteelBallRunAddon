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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.UUID;

@EventBusSubscriber
public record DetonativeItemComponent(UUID uuid, float explosionPower) {
    public static final Codec<DetonativeItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                UUIDUtil.CODEC.optionalFieldOf("uuid", UUID.fromString("e92283d5-e2de-4640-abb0-30ae2bb19181")).forGetter(DetonativeItemComponent::uuid),
                Codec.FLOAT.fieldOf("explosionPower").forGetter(DetonativeItemComponent::explosionPower)
            ).apply(instance, DetonativeItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonativeItemComponent> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, DetonativeItemComponent::uuid,
            ByteBufCodecs.FLOAT, DetonativeItemComponent::explosionPower,
        DetonativeItemComponent::new);

    public static void setExplosionPower(ItemStack stack, UUID uuid, float explosionPower) {
        stack.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(uuid, explosionPower));
    }

    public void explode(Entity owner) {
        var explosion = owner.level().explode(owner, owner.position().x, owner.position().y, owner.position().z,
                explosionPower(), Level.ExplosionInteraction.TNT);
        explosion.finalizeExplosion(true);
    }

    public void explodeAndShrink(Entity owner, ItemStack itemStack) {
        explode(owner);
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
            if (stack.get(AddonItemComponents.DETONATIVE).uuid() != null &&
                    hasDetonatorForItem(event.getEntity(), stack.get(AddonItemComponents.DETONATIVE))) {
                event.getToolTip().add(Component.translatable(RipplesAddon.MOD_ID + ".tooltip.detonative_is_rigged").withStyle(ChatFormatting.DARK_RED));
            }
        }
    }

    private static boolean hasDetonatorForItem(Player player, DetonativeItemComponent detonative) {
        return player.getInventory().contains(item -> {
            var component = item.get(AddonItemComponents.DETONATOR);
            if (component != null && component.uuid().isPresent() && component.uuid().get().equals(detonative.uuid()))
                return true;
            return false;
        });
    }
}
