package com.bocrc.ripples_balls.item.component;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@EventBusSubscriber
public class DetonatorItemComponent {
    private int delay;
    private int countDown;
    private List<DetonativeItemComponent> targets = new ArrayList<>();
    private static float RANGE = 20f;

    public DetonatorItemComponent(int delay, int countDown) {
        this.delay = delay;
        this.countDown = countDown;
    }

    public DetonatorItemComponent(int delay, int countDown, List<DetonativeItemComponent> targets) {
        this.delay = delay;
        this.countDown = countDown;
        this.targets = targets;
    }

    public static final Codec<DetonatorItemComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("delay").forGetter(DetonatorItemComponent::delay),
                    Codec.INT.fieldOf("countDown").forGetter(DetonatorItemComponent::countDown),
                    DetonativeItemComponent.CODEC.listOf().optionalFieldOf("targets", new ArrayList<>()).forGetter(DetonatorItemComponent::targets)
            ).apply(instance, DetonatorItemComponent::new));

    public static final StreamCodec<ByteBuf, DetonatorItemComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DetonatorItemComponent::delay,
            ByteBufCodecs.INT, DetonatorItemComponent::countDown,
            DetonativeItemComponent.UNIT_STREAM_CODEC.apply(ByteBufCodecs.list()), DetonatorItemComponent::targets,
            DetonatorItemComponent::new
    );

    public void tryExplode(Entity owner) {
        if (!owner.level().isClientSide()) {
            AABB boundingBox = owner.getBoundingBox().inflate(RANGE);
            owner.level().getEntities(owner, boundingBox, e -> e instanceof ItemEntity).forEach(e -> {
                ItemEntity item = (ItemEntity) e;
                var component = item.getItem().get(AddonItemComponents.DETONATIVE);
                if (component != null && targets().contains(component)) {
                    targets.remove(component);
                    component.explode(item);
                }
            });
            owner.level().getEntities((Entity) null, boundingBox, e -> e instanceof LivingEntity).forEach(e -> {
                LivingEntity living = (LivingEntity) e;
                living.getAllSlots().forEach(item -> {
                    var component = item.get(AddonItemComponents.DETONATIVE);
                    if (component != null && targets.contains(component)) {
                        targets.remove(component);
                        component.explode(living);
                    }
                });
            });
        }
    }

    @SubscribeEvent @SuppressWarnings("all")
    public static void onItemTooltip(ItemTooltipEvent event){
        ItemStack stack = event.getItemStack();
        if (stack.has(AddonItemComponents.DETONATOR.get())){
            if (!stack.get(AddonItemComponents.DETONATOR).targets().isEmpty()) {
                event.getToolTip().add(Component.translatable(RipplesAddon.MOD_ID + ".tooltip.detonator_has_target").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
    }

    public int delay() {
        return delay;
    }

    public int countDown() {
        return countDown;
    }

    public void addTarget(DetonativeItemComponent target) {
        targets.add(target);
    }

    public List<DetonativeItemComponent> targets() {
        return targets;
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
                    && this.targets == ex.targets;
        }
    }
}