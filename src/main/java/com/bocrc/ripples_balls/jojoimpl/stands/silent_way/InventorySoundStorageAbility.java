package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.github.standobyte.jojo.client.input.AbilityInputState;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.github.standobyte.jojo.util.functions.ItemUtil;
import com.github.standobyte.jojo.util.functions_network.NetworkUtil;
import com.github.standobyte.jojo.util.objects_mc.ContainerSlotInput;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class InventorySoundStorageAbility extends StandEntityAbility {

    public InventorySoundStorageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, PutSoundItem::new);
        usageGroup = AbilityUsageGroup.INVENTORY;
        setDefaultPhaseLength(ActionPhase.PERFORM,1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }
    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null){
            Optional<OwnSoundEffect> effectOptional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
            if(effectOptional.isPresent() && effectOptional.get().getCurrAmount()>0){
                return super.checkSpecificConditions(context);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public AbilityInputState cl_abilityInputState(Power<?> context) {
        AbilityInputState state = AbilityInputState.init();
        state.setFlag(AbilityInputState.ONLY_IN_CONTAINER, true);
        return state;
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (isClientPlayer) {
            ContainerSlotInput hoveredItem = ContainerSlotInput.cl_HoveredSlot();
            NetworkUtil.writeOptionally(hoveredItem, serverboundBuf, ContainerSlotInput.STREAM_CODEC);
        }
    }

    public static class PutSoundItem extends EntityActionInstance {
        private Optional<ContainerSlotInput> inputInvSlot = Optional.empty();
        private ItemStack soundStack = ItemStack.EMPTY;
        public PutSoundItem(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void extraClientInput(FriendlyByteBuf input) {
            inputInvSlot = NetworkUtil.readOptional(input, ContainerSlotInput.STREAM_CODEC);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            if (inputInvSlot != null && inputInvSlot.isPresent() && powerUser.getEntity(level()) instanceof Player player) {
                soundStack = inputInvSlot.get().getItem(player);
            }
        }

        @Override
        public void actionPerformStart() {
            Level level = level();
            if(!level.isClientSide){
                if(soundStack != null && !soundStack.isEmpty()){
                    if(getPowerUser() instanceof Player player){
                        ServerLevel serverLevel = (ServerLevel) level();
                        ItemTracker tracker = ItemTracking.getItemTracker(soundStack, level);
                        if(tracker == null){
                            ItemStack newStack = soundStack.copyWithCount(1);
                            soundStack.shrink(1);
                            tracker = ItemTracking.getItemTracking(level).startTracking(newStack, serverLevel);
                            tracker.context = SoundCloudEffect.TRACKER_CONTEXT;
                            ItemUtil.giveItemTo(player,newStack,true);
                        }
                        tracker.setTrackedByPlayer(player);
                        UUID trackerId = tracker.trackerId;
                        StandPower power = StandPower.get(player);
                        if(power != null){
                            power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                                SoundCloudEffect newEffect = AddonStandEffects.SILENT_WAY.get().create(level);
                                power.userStandEffects.addEffect(newEffect.withTracker(trackerId).withSound(effect.getInnerSound()));
                            });
                            power.addExp(0.02f);
                        }
                    }
                }else {
                    setPhase(ActionPhase.RECOVERY, 0);
                    syncPhaseChanges();
                }
            }

        }

        @Override
        public boolean canBeCancelledInto(EntityActionType cancellingAbility) {
            return true;
        }


    }

}