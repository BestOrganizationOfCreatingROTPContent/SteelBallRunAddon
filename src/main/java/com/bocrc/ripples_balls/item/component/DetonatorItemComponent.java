package com.bocrc.ripples_balls.item.component;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.Objects;
import java.util.UUID;

public class DetonatorItemComponent {
    private final int delay;
    private final int countDown;
    private final UUID uuid;
    private static float RANGE = 20f;

    public DetonatorItemComponent(int delay, int countDown) {
        this.delay = delay;
        this.countDown = countDown;
        this.uuid = UUID.randomUUID();
    }

    public DetonatorItemComponent(int delay, int countDown, UUID uuid) {
        this.delay = delay;
        this.countDown = countDown;
        this.uuid = uuid;
    }

    public static final Codec<DetonatorItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
            Codec.INT.fieldOf("delay").forGetter(DetonatorItemComponent::delay),
            Codec.INT.fieldOf("countDown").forGetter(DetonatorItemComponent::countDown),
            UUIDUtil.CODEC.optionalFieldOf("uuid", UUID.fromString("e93f20ac-01b2-4a14-816c-ecec98388b1a")).forGetter(DetonatorItemComponent::uuid)
            ).apply(instance, DetonatorItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonatorItemComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DetonatorItemComponent::delay,
            ByteBufCodecs.INT, DetonatorItemComponent::countDown,
            UUIDUtil.STREAM_CODEC, DetonatorItemComponent::uuid,
            DetonatorItemComponent::new
    );

    public void tryExplode(Entity owner) {
        if (!owner.level().isClientSide()) {
            AABB boundingBox = owner.getBoundingBox().inflate(RANGE);
            for (var e : owner.level().getEntities(owner, boundingBox, e -> e instanceof ItemEntity)) {
                ItemEntity item = (ItemEntity) e;
                var component = item.getItem().get(AddonItemComponents.DETONATIVE);
                if (component != null && uuid.equals(component.uuid())) {
                    component.explodeAndShrink(item);
                }
            }
            for (var e : owner.level().getEntities((Entity) null, boundingBox, e -> e instanceof LivingEntity)) {
                LivingEntity living = (LivingEntity) e;
                living.getAllSlots().forEach(item -> {
                    var component = item.get(AddonItemComponents.DETONATIVE);
                    if (component != null && uuid.equals(component.uuid())) {
                        component.explodeAndShrink(living, item);
                    }
                });
            }
        }
    }

    public int delay() {
        return delay;
    }

    public int countDown() {
        return countDown;
    }

    public void copyUUID(ItemStack target) {
        var component = target.get(AddonItemComponents.DETONATIVE);
        if (component != null) {
            target.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(uuid(), component.explosionPower()));
        }
    }

    public UUID uuid() {
        return uuid;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.delay, this.countDown);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else {
            return obj instanceof DetonatorItemComponent ex
                    && this.delay == ex.delay
                    && this.countDown == ex.countDown
                    && this.uuid.equals(ex.uuid);
        }
    }
}