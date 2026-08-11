package com.bocrc.ripples_balls.item.component;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record DetonativeItemComponent(float explosionPower) {
    public static final Codec<DetonativeItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                Codec.FLOAT.fieldOf("explosionPower").forGetter(DetonativeItemComponent::explosionPower)
            ).apply(instance, DetonativeItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonativeItemComponent> STREAM_CODEC =
            ByteBufCodecs.FLOAT.map(DetonativeItemComponent::new, DetonativeItemComponent::explosionPower);

    public static void setExplosionPower(ItemStack stack, float explosionPower) {
        stack.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(explosionPower));
    }

    public void explode(Entity owner) {
        var explosion = owner.level().explode(owner, owner.position().x, owner.position().y, owner.position().z,
                explosionPower(), Level.ExplosionInteraction.TNT);
        explosion.finalizeExplosion(true);
    }
}
