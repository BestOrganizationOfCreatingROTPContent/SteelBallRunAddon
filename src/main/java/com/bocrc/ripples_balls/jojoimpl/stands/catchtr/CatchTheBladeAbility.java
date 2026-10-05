package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.core.RainBladeEntity;
import com.bocrc.ripples_balls.network.toClient.StandSoundPacket;
import com.github.standobyte.jojo.init.ModSoundEvents;
import com.github.standobyte.jojo.network.s2c.StandSkinSoundPacket;
import com.github.standobyte.jojo.powersystem.Moveset;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.AvailableAbilities;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import net.minecraft.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CatchTheBladeAbility extends CatchTheAbility{

    public CatchTheBladeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, CatchingTheBlade::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP,5);
        setDefaultPhaseLength(ActionPhase.PERFORM,2);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);

    }


    @Nullable
    @Override
    public Ability replaceWithSubAbility(Power<?> context, AvailableAbilities abilities) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if (standPower != null) {
            Moveset moveset = standPower.getMoveset();
            LivingEntity user = context.getUser();
            if(freeHand(user,InteractionHand.MAIN_HAND) && freeHand(user,InteractionHand.OFF_HAND)){
                Ability punch = getVineCombo(context.getUser(), moveset);
                if (punch != null) return punch;
            }
            if(!freeHand(user,InteractionHand.MAIN_HAND)){
                return standPower.getAbility(bladeNames.getLast());
            }

        }
        return super.replaceWithSubAbility(context, abilities);
    }

    @Deprecated
    protected List<String> bladeNames = Util.make(new ArrayList<>(), list -> {
        list.add("ctr_rain_blade");
        list.add("ctr_rain_blade2");
    });


    public static boolean freeHand(LivingEntity user, InteractionHand hand){
        return user.getItemInHand(hand).is(AddonItems.RAIN_BLADE) || user.getItemInHand(hand).isEmpty();
    }

    protected Ability getVineCombo(LivingEntity livingEntity, Moveset moveset){
        int startFromVine = 0;
        AbilityId curAbility = LivingComponentAction.getComponent(livingEntity).comboString.getLast();
        int size = bladeNames.size();
        if (curAbility != null) {
            String actionName = curAbility.nameInMoveset();
            for (int i = 0; i < size; i++) {
                if (bladeNames.get(i).equals(actionName)) {
                    startFromVine = i + 1;
                    break;
                }
            }
        }

        for (int i = 0; i < size; i++) {
            int index = (startFromVine + i) % size;
            String nextPunchName = bladeNames.get(index);
            Ability nextPunch = moveset.getAbility(nextPunchName);
            if (nextPunch != null) {
                return nextPunch;
            }
        }

        return null;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if(freeHand(context.getUser(), InteractionHand.MAIN_HAND) || freeHand(context.getUser(), InteractionHand.OFF_HAND)){
            return super.checkSpecificConditions(context);
        }
        return ConditionCheck.NEGATIVE;
    }


    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if(action.getPowerUser().getMainArm() == HumanoidArm.LEFT){
            return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_l"),false);
        }
        return super.getEntityAnim(action);
    }

    public static class CatchingTheBlade extends EntityActionInstance {
        public CatchingTheBlade(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if(newPhase == ActionPhase.WINDUP){
                InteractionHand hand = LivingComponentAction.getComponent(performer).getAction().ability.getAbilityId().nameInMoveset().toString().contains("2")?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
                if(performer.getItemInHand(hand).isEmpty()){
                    ItemStack rainBlade = AddonItems.RAIN_BLADE.toStack();
                    performer.setItemInHand(hand,rainBlade);
                }
            }
        }

        @Override
        public void actionPerformEnd() {

            InteractionHand hand = LivingComponentAction.getComponent(performer).getAction().ability.getAbilityId().nameInMoveset().toString().contains("2")?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            ItemStack stack = performer.getItemInHand(hand);
            if(stack.is(AddonItems.RAIN_BLADE)){
                RainBladeEntity rainBlade = new RainBladeEntity(performer,level(),stack.copyWithCount(1));
                stack.setCount(stack.getCount()-1);
                double damage = 4;
                double range = 10;
                StandPower standPower = StandPower.get(performer);
                if(standPower != null && standPower.getPowerType() != null && standPower.getPowerType().getStandStats() != null) {
                    damage = StandStatFormulas.getLightAttackDamage(standPower.getPowerType().getStandStats().power());
                    range = standPower.getPowerType().getStandStats().rangeMax();
                }
                rainBlade.setRange((float) range);
                rainBlade.setDamage((float) damage);
                rainBlade.shootFromRotation(performer,1F,1.2f);
                if(!level().isClientSide){
                    level().addFreshEntity(rainBlade);
                }
            }
        }

        @Override
        public void actionPerformStart() {
            if(!level().isClientSide){
                StandPower standPower = StandPower.get(performer);
                if(standPower != null){
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer,new StandSoundPacket(performer.getId(), ModSoundEvents.STAND_PUNCH_SWING,false,1, 1));

                }

            }
        }
    }
}