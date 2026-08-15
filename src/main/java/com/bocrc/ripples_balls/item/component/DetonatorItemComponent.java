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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.Optional;
import java.util.UUID;

public record DetonatorItemComponent(int delay, int countDown, Optional<UUID> uuid) {
    private static final float RANGE = 20f;

    @Deprecated
    public DetonatorItemComponent(int delay, int countDown) {
        this(delay, countDown, Optional.empty());
    }

    public static final Codec<DetonatorItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("delay").forGetter(DetonatorItemComponent::delay),
                    Codec.INT.fieldOf("countDown").forGetter(DetonatorItemComponent::countDown),
                    UUIDUtil.CODEC.optionalFieldOf("uuid").forGetter(DetonatorItemComponent::uuid)
            ).apply(instance, DetonatorItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonatorItemComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DetonatorItemComponent::delay,
            ByteBufCodecs.INT, DetonatorItemComponent::countDown,
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional), DetonatorItemComponent::uuid,
            DetonatorItemComponent::new
    );

    public void tryExplode(Entity owner) {
        if (!owner.level().isClientSide() && uuid().isPresent()) {
            AABB boundingBox = owner.getBoundingBox().inflate(RANGE);
            for (var e : owner.level().getEntities(owner, boundingBox, e -> e instanceof ItemEntity)) {
                ItemEntity item = (ItemEntity) e;
                var component = item.getItem().get(AddonItemComponents.DETONATIVE);
                if (component != null && component.uuid().isPresent() && uuid.get().equals(component.uuid().get())) {
                    component.explodeAndShrink(item);
                }
            }
            for (var e : owner.level().getEntities((Entity) null, boundingBox, e -> e instanceof LivingEntity)) {
                LivingEntity living = (LivingEntity) e;
                if (living instanceof Player player) {
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack item = player.getInventory().getItem(i);
                        var component = item.get(AddonItemComponents.DETONATIVE);
                        if (component != null && component.uuid().isPresent() &&  uuid.get().equals(component.uuid().get())) {
                            component.explodeAndShrink(living, item);
                        }
                    }
                } else {
                    living.getAllSlots().forEach(item -> {
                        var component = item.get(AddonItemComponents.DETONATIVE);
                        if (component != null && component.uuid().isPresent() &&  uuid.get().equals(component.uuid().get())) {
                            component.explodeAndShrink(living, item);
                        }
                    });
                }
            }
        }
    }

    public void copyUUID(ItemStack target) {
        var component = target.get(AddonItemComponents.DETONATIVE);
        if (component != null) {
            target.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(uuid(), component.explosionPower()));
        }
    }
}