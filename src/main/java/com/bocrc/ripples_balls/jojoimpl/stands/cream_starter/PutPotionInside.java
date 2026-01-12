package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;

import java.util.Optional;

public class PutPotionInside extends CreamStarterAbility{

    public PutPotionInside(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,PuttingPotionInside::new);
        this.usageGroup = AbilityUsageGroup.SPECIAL;
        this.setDefaultPhaseLength(ActionPhase.WINDUP,10);
        this.setDefaultPhaseLength(ActionPhase.PERFORM,1);
        this.setDefaultPhaseLength(ActionPhase.RECOVERY, 1);
    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        if(super.checkConditions(context) == ConditionCheck.POSITIVE){
            LivingEntity user = context.getUser();
            InteractionHand hand = CreamStarterUtil.whichHand(user) == InteractionHand.MAIN_HAND? InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            if( user.getItemInHand(hand).getItem() instanceof PotionItem){
                return ConditionCheck.POSITIVE;
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class PuttingPotionInside extends EntityActionInstance{
        ItemStack potion;
        InteractionHand hand;
        public PuttingPotionInside(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if(phase == ActionPhase.PERFORM){
                ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(performer);
                CreamStarterData creamStarterData = stack.get(SteelComponents.CREAM_STARTER);
                if(creamStarterData != null){
                    InteractionHand creamHand = CreamStarterUtil.whichHand(performer);
                    if(creamHand != null){
                        hand = creamHand == InteractionHand.MAIN_HAND? InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
                        potion = performer.getItemInHand(hand);
                        creamStarterData.setEffect(potion);
                        creamStarterData.setMeatEffect(Math.min(60, creamStarterData.getMeat()));
                        RipplesAddon.getLogger().debug("Ticks {}",curPhaseTick);
                    }

                }
            }

            if(phase == ActionPhase.RECOVERY){
                if(!level().isClientSide){
                    ItemEntity item = new ItemEntity(level(),performer.getX(),performer.getY(),performer.getZ(), new ItemStack(Items.GLASS_BOTTLE));
                    level().addFreshEntity(item);
                    if(potion != null && !potion.isEmpty() && hand != null){
                        ItemStack stack = potion.copy();
                        stack.shrink(1);
                        performer.setItemInHand(hand,stack);
                    }
                }
            }

        }

        @Override
        public void actionPerformEnd() {

        }

        @Override
        public void actionPerformStart() {


        }
    }

}
