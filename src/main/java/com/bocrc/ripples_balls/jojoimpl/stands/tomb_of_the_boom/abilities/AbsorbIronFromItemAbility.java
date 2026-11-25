package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.client.input.AbilityInputState;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.util.functions_network.NetworkUtil;
import com.github.standobyte.jojo.util.objects_mc.ContainerSlotInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class AbsorbIronFromItemAbility extends StandEntityAbility {
    // todo move to ability config
    public static final float BREAK_EFFICIENCY = 50.0f;
    public static final int BREAK_SPEED = 1;

    public AbsorbIronFromItemAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, AbsorbIronFromItem::new);
        usageGroup = AbilityUsageGroup.INVENTORY;
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    public AbilityInputState cl_abilityInputState(Power<?> context) {
        AbilityInputState state = AbilityInputState.init();
        state.setFlag(AbilityInputState.ONLY_IN_CONTAINER, true);
        return state;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context.getUser().level().isClientSide()) {
            Screen screen = Minecraft.getInstance().screen;
            if (screen instanceof AbstractContainerScreen invScreen) {
                boolean active = false;
                if (!InputHandler.inputsDisabled) {
                    Slot hovered = invScreen.getSlotUnderMouse();
                    if (hovered != null) {
                        ItemStack item = hovered.getItem();
                        active = TotBUtil.itemContainsIron(item);
                    }
                }
                if (!active) {
                    return ConditionCheck.NEGATIVE;
                }
            }
        }

        return super.checkSpecificConditions(context);
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (isClientPlayer) {
            ContainerSlotInput hoveredItem = ContainerSlotInput.cl_HoveredSlot();
            NetworkUtil.writeOptionally(hoveredItem, serverboundBuf, ContainerSlotInput.STREAM_CODEC);
        }
    }

    public static class AbsorbIronFromItem extends EntityActionInstance {
        private Optional<ContainerSlotInput> inputInvSlot = Optional.empty();
        private ItemStack drainedStack = ItemStack.EMPTY;

        public AbsorbIronFromItem(EntityActionType ability) {
            super(ability);
            standRegensStamina = true;
        }

        @Override
        public void onButtonStopHold() {
            startRecovery();
        }

        @Override
        public boolean canBeCancelledInto(@Nullable EntityActionType cancellingAbility) {
            return true;
        }

        @Override
        public void extraClientInput(FriendlyByteBuf input) {
            inputInvSlot = NetworkUtil.readOptional(input, ContainerSlotInput.STREAM_CODEC);
        }

        @Override
        public void onActionSet(@javax.annotation.Nullable EntityActionInstance prevAction) {
            if (inputInvSlot != null && inputInvSlot.isPresent() && powerUser.getEntity(level()) instanceof Player player) {
                drainedStack = inputInvSlot.get().getItem(player);
            }
        }

        @Override
        public void actionTick() {
            //if (!level().isClientSide() && TotBUtil.itemContainsIron(drainedStack)) {
                if (performer instanceof StandEntity stand) {
                    StandPower power = stand.getUserPower();
                    if (power == null) return;
                    drainItem(power);
                }
            //}
        }

        private void drainItem(StandPower power) {
            if (drainedStack.isDamageableItem()) {
                drainAndBreak(power);
            } else power.consumeStamina(-1, true);
        }

        private void drainAndBreak(StandPower power) {
            if (power.getUser() instanceof ServerPlayer player) {
                int drainedValue = Math.min(BREAK_SPEED, drainedStack.getMaxDamage() - drainedStack.getDamageValue());
                drainedStack.hurtAndBreak(drainedValue, player.serverLevel(), player, i -> {});
                power.consumeStamina(-drainedValue * BREAK_EFFICIENCY, true);
            }
        }
    }
}
