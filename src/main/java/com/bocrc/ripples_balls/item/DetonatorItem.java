package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.item.component.DetonativeItemComponent;
import com.bocrc.ripples_balls.item.component.DetonatorItemComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DetonatorItem extends Item {
    public static final int DEFAULT_DELAY = 10;

    public DetonatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        InteractionHand otherHand;

        switch (usedHand) {
            case MAIN_HAND -> otherHand = InteractionHand.OFF_HAND;
            default -> otherHand = InteractionHand.MAIN_HAND;
        }

        ItemStack otherStack = player.getItemInHand(otherHand);
        var otherComponent = otherStack.get(AddonItemComponents.DETONATIVE);
        if (otherComponent != null) {
            var component = getComponent(stack);
            if (component != null &&
                    ((player.isShiftKeyDown() && !otherComponent.uuid().isEmpty()) ||
                    (!player.isShiftKeyDown() && otherComponent.uuid().isEmpty()))) {
                if (!player.isShiftKeyDown()) {
                    if (component.uuid().isEmpty()) {
                        component = new DetonatorItemComponent(component.delay(), component.countDown(), Optional.of(UUID.randomUUID()));
                        stack.set(AddonItemComponents.DETONATOR, component);
                    }
                    component.copyUUID(otherStack);
                    player.swing(otherHand);
                } else {
                    otherStack.set(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(Optional.empty(), otherComponent.explosionPower()));
                }
                return InteractionResultHolder.success(stack);
            }
        }

        click(player, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (isActive(stack)) {
            int countDown = getCountDown(stack);
            if (countDown == 0) {
                detonate(entity, stack);
            }
            setCountDown(countDown - 1, stack);
        }
    }

    protected void click(Entity owner, ItemStack stack) {
        owner.playSound(SoundEvents.STONE_BUTTON_CLICK_ON);

        setCountDown(getDelay(stack), stack);
    }

    protected void detonate(Entity owner, ItemStack stack) {
        owner.playSound(SoundEvents.STONE_BUTTON_CLICK_OFF);

        if (!owner.level().isClientSide()) {
            var component = getComponent(stack);
            if (component != null) component.tryExplode(owner);
        }
    }

    public static void setDelay(int delay, ItemStack stack) {
        var uuid = stack.get(AddonItemComponents.DETONATOR).uuid();
        stack.set(AddonItemComponents.DETONATOR, new DetonatorItemComponent(delay, getCountDown(stack), uuid));
    }

    public static int getDelay(ItemStack stack) {
        var component = getComponent(stack);
        if (component != null) {
            return component.delay();
        } else return DEFAULT_DELAY;
    }

    public static boolean isActive(ItemStack stack) {
        return getCountDown(stack) > -1;
    }

    public static void setCountDown(int countDown, ItemStack stack) {
        Optional<UUID> uuid;
        if (stack.get(AddonItemComponents.DETONATOR) != null) {
            uuid = stack.get(AddonItemComponents.DETONATOR).uuid();
        } else uuid = Optional.of(UUID.randomUUID());
        stack.set(AddonItemComponents.DETONATOR, new DetonatorItemComponent(getDelay(stack), countDown, uuid));
    }

    public static int getCountDown(ItemStack stack) {
        var component = getComponent(stack);
        if (component != null) {
            return component.countDown();
        } else return -1; // if countDown is not initialized
    }

    @Nullable
    private static DetonatorItemComponent getComponent(ItemStack stack) {
        return stack.get(AddonItemComponents.DETONATOR);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable(String.format("tooltip.%s.detonator_link", RipplesAddon.MOD_ID)).withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable(String.format("tooltip.%s.detonator_delay", RipplesAddon.MOD_ID), getDelay(stack)).withStyle(ChatFormatting.GRAY));
    }
}
