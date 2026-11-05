package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.function.Predicate;

public class PutItemAction extends CreamStarterAbility{

    public PutItemAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, PutItem::new);
        this.usageGroup = AbilityUsageGroup.COMBAT;
        this.setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE,15);
        this.setDefaultPhaseLength(ActionPhase.PERFORM,1);
        this.setDefaultPhaseLength(ActionPhase.RECOVERY, 6);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        InteractionHand hand = CreamStarterUtil.whichHand(context.getUser());
        if(hand != null){
            InteractionHand item = hand == InteractionHand.MAIN_HAND? InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            if(CreamStarterUtil.canUseItem(context.getUser().getItemInHand(item))){
                LivingEntity user = context.getUser();

                Vec3 lookVec = user.getLookAngle();
                Vec3 startPos = user.getEyePosition();
                double distance = 3.0;
                Vec3 endPos = startPos.add(lookVec.scale(distance));
                AABB searchBox = user.getBoundingBox().inflate(distance).move(lookVec.scale(distance * 0.5));
                EntityHitResult result = ProjectileUtil.getEntityHitResult(user, startPos, endPos, searchBox,
                        entity -> entity != user && entity instanceof LivingEntity, distance * distance);
                if (result != null && result.getEntity() instanceof LivingEntity living) {
                    return super.checkSpecificConditions(context);
                }
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class PutItem extends EntityActionInstance{

        public PutItem(EntityActionType ability) {
            super(ability);
        }



        @Override
        public void actionPerformStart() {
            if(!level().isClientSide){
                InteractionHand hand = CreamStarterUtil.whichHand(performer);
                InteractionHand item = hand == InteractionHand.MAIN_HAND? InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;

                Vec3 lookVec = performer.getLookAngle();
                Vec3 startPos = performer.getEyePosition();
                double distance = 3.0;
                Vec3 endPos = startPos.add(lookVec.scale(distance));
                AABB searchBox = performer.getBoundingBox().inflate(distance).move(lookVec.scale(distance * 0.5));
                EntityHitResult result = ProjectileUtil.getEntityHitResult(performer, startPos, endPos, searchBox,
                        entity -> entity != performer && entity instanceof LivingEntity, distance * distance);
                if (result != null && result.getEntity() instanceof LivingEntity target){
                    ItemStack used = performer.getItemInHand(item);
                    if(!used.isEmpty()){
                        boolean happened = CreamStarterUtil.ITEM_ACTION.entrySet().stream().anyMatch(entry->{
                            boolean triggered = false;
                            Predicate<ItemStack> itemCheck = entry.getKey();
                            TriConsumer<LivingEntity, ItemStack, LivingEntity> itemEffect = entry.getValue();
                            if (itemCheck.test(used) && !level().isClientSide) {
                                itemEffect.accept(target, used, performer);
                                triggered = true;
                                used.shrink(1);
                            }
                            return triggered;
                        });
                        if(happened){
                            StandPower standPower = StandPower.get(performer);
                            if(standPower != null && !level().isClientSide){
                                standPower.addExp(.2F);
                            }
                        }
                    }

                }



            }
            if(level().isClientSide){
                level().playLocalSound(performer, ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(performer)),performer.getSoundSource(),1,1);
            }

        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() == ActionPhase.RECOVERY) return;
            setPhaseStart(ActionPhase.RECOVERY);
            syncPhaseChanges();
        }
    }
}
