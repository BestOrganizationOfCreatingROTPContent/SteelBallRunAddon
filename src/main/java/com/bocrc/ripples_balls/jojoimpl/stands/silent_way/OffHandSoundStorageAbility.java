package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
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
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

public class OffHandSoundStorageAbility extends SilentAbility {

    public OffHandSoundStorageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        usageGroup = AbilityUsageGroup.SPECIAL;
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
        createActionObj = OffHanded::new;
    }

    @Override
    protected LivingEntity getPerformer(LivingEntity user) {
        StandPower standPower = StandPower.get(user);
        if(standPower != null && standPower.getSummonedStandEntity() != null){
            StandEntity stand = standPower.getSummonedStandEntity();
            if(!stand.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()){
                return stand;
            }
        }
        return user;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();;
        LivingEntity performer = getPerformer(user);
        if(performer.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty() && !performer.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()){
            return super.checkSpecificConditions(context);
        }
       return ConditionCheck.NEGATIVE;
    }

    public static class OffHanded extends EntityActionInstance{
        public OffHanded(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformEnd() {
            Level level = level();
            if(!level.isClientSide){
                ItemStack soundStack = performer.getItemBySlot(EquipmentSlot.MAINHAND);
                if(!soundStack.isEmpty()){
                    if(getPowerUser() instanceof Player player){
                        ServerLevel serverLevel = (ServerLevel) level();
                        ItemTracker tracker = ItemTracking.getItemTracker(soundStack, level);
                        if(tracker == null){
                            ItemStack newStack = soundStack.copyWithCount(1);
                            soundStack.shrink(1);
                            tracker = ItemTracking.getItemTracking(level).startTracking(newStack, serverLevel);
                            tracker.context = SoundCloudEffect.TRACKER_CONTEXT;
                            performer.setItemSlot(EquipmentSlot.OFFHAND,newStack);
                        }
                        else {
                            performer.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                            performer.setItemSlot(EquipmentSlot.OFFHAND,soundStack);
                        }
                        tracker.setTrackedByPlayer(player);
                        UUID trackerId = tracker.trackerId;
                        StandPower power = StandPower.get(player);
                        if(power != null){
                            power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                                SoundCloudEffect newEffect = AddonStandEffects.SILENT_WAY.get().create(level);
                                power.userStandEffects.addEffect(newEffect.withTracker(trackerId).withSound(effect.getInnerSound()));
                                effect.addAmount(effect.getInnerSound(),-1);
                                if(player instanceof ServerPlayer serverPlayer){
                                    PacketDistributor.sendToPlayer(serverPlayer,new UpdateAmountPacket(player.getId(),effect.getInnerSound(),effect.getAmount(effect.getInnerSound())));
                                }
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
    }
}