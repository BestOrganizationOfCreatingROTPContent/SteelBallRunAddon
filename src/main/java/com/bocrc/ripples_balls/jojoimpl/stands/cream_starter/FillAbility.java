package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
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
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FillAbility extends CreamStarterAbility {

    public FillAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.SPECIAL;
        this.setDefaultPhaseLength(ActionPhase.PERFORM,Float.MAX_VALUE);
        this.setDefaultPhaseLength(ActionPhase.RECOVERY, 0);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if(user != null && !hasMeatInHand(user).isEmpty()){
            return super.checkSpecificConditions(context);
        }
        return ConditionCheck.NEGATIVE;
    }

    public void initActionFromConfig(EntityActionInstance action, Level level, LivingEntity powerUser, LivingEntity performer) {
        super.initActionFromConfig(action, level, powerUser, performer);
        if (!level.isClientSide() && performer instanceof StandEntity stand) {
            action.phasesLength.put(ActionPhase.PERFORM, Float.MAX_VALUE);
        }

    }

    public static ItemStack hasMeatInHand(LivingEntity user){
        ItemStack itemStack = ItemStack.EMPTY;
        if(user.getItemInHand(InteractionHand.MAIN_HAND).is(ItemTags.WOLF_FOOD)){
            itemStack =user.getItemInHand(InteractionHand.MAIN_HAND);
        } else if (user.getItemInHand(InteractionHand.OFF_HAND).is(ItemTags.WOLF_FOOD)) {
            itemStack= user.getItemInHand(InteractionHand.OFF_HAND);
        }
        return itemStack;
    }

    @Override
    public EntityActionInstance createActionObj() {
        return new FillingCreamStarter(this);
    }

    public static class FillingCreamStarter extends EntityActionInstance{
        private int ticks;
        public FillingCreamStarter(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            ticks = 0;
        }

        @Override
        public void actionTick() {
            if (this.getPhase() == ActionPhase.PERFORM){
                LivingEntity user = this.performer;
                if(user != null){
                    ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(user);
                    ItemStack meat = hasMeatInHand(user);
                    if(!stack.isEmpty() && !meat.isEmpty()){
                        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
                        if(data != null && data.getMeat() < CreamStarterItem.MAX_AMMO){
                            if(meat.getFoodProperties(user)!= null){
                                if(ticks%30==2){
                                    data.setMeat(Math.min(data.getMeat()+40*meat.getFoodProperties(user).nutrition(), CreamStarterItem.MAX_AMMO));
                                    meat.setCount(meat.getCount()-1);
                                    if(user.level().isClientSide){
                                        user.level().playLocalSound(user,
                                                ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.ABSORB.get(), StandPower.get(user)),user.getSoundSource(),1,1);
                                    }else {
                                        user.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                                    }
                                }
                                ticks +=1;
                            }else {
                                this.setPhase(ActionPhase.RECOVERY,10);
                            }

                        }else {
                            this.setPhase(ActionPhase.RECOVERY,10);
                        }
                    }else {
                        this.setPhase(ActionPhase.RECOVERY,10);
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
