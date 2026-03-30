package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class AutoHealAbility extends CreamStarterAbility{
    public static int meatNeeded = 5;
    public AutoHealAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.UTILITY;
        this.setDefaultPhaseLength(ActionPhase.PERFORM,Float.MAX_VALUE);
        this.setDefaultPhaseLength(ActionPhase.RECOVERY, 10);
    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        return super.checkConditions(context);
    }

    @Override
    public int meatNeeded(){
        return meatNeeded;
    }

    @Override
    public EntityActionInstance createActionObj() {
        return new AutoHealInstance(this);
    }

    public static class AutoHealInstance extends EntityActionInstance{

        public AutoHealInstance(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (this.getPhase() == ActionPhase.PERFORM){
                LivingEntity user = this.performer;
                if(user != null){
                    ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(user);
                    CreamStarterData data = stack.get(SteelComponents.CREAM_STARTER);
                    if(data != null){
                        int meat = AutoHealAbility.meatNeeded;
                        if(data.getMeat() >= meat && user.getHealth() < user.getMaxHealth()){
                            data.setMeat(data.getMeat()-meat);
                            StandPower power = StandPower.get(user);
                            if(power != null && StandPower.get(user).hasPower()){
                                power.consumeStamina(8,false);
                                if(!user.level().isClientSide){
                                    power.addExp(.1F);
                                }

                            }
                            if(!user.level().isClientSide){
                                user.heal(.25F);
                            }else {
                                user.level().playLocalSound(user,
                                        ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(user)),user.getSoundSource(),1,1);
                            }
                        }else {
                            this.setPhase(ActionPhase.RECOVERY,5);
                        }
                    }
                }
            }
        }


        public void onSetPhase(ActionPhase newPhase) {
            this.userWalkSpeed = newPhase == ActionPhase.PERFORM ? 0.6F : 1.0F;
        }

        public void onButtonStopHold() {
            if (this.getPhase() != ActionPhase.RECOVERY) {
                this.setPhaseStart(ActionPhase.RECOVERY);
                this.syncPhaseChanges();
            }

        }
    }
}
