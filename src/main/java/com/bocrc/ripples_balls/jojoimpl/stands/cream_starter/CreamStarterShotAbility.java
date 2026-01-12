package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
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
import net.minecraft.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;

public class CreamStarterShotAbility extends CreamStarterAbility{
    public static int meatNeeded = 1;

    public CreamStarterShotAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ShotCreamInstance::new);
        this.usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP, 1);
        setDefaultPhaseLength(ActionPhase.PERFORM, 40);
        setDefaultPhaseLength(ActionPhase.RECOVERY,1);
    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        if(super.checkConditions(context)==ConditionCheck.POSITIVE){
            if(context.getUser() instanceof Player player && !player.getCooldowns().isOnCooldown(AddonItems.CREAM_STARTER.get())){
                return ConditionCheck.POSITIVE;
            }
            if(!(context.getUser() instanceof Player)){
                return ConditionCheck.POSITIVE;
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class ShotCreamInstance extends EntityActionInstance {
        private Vec3 prevPos;
        public ShotCreamInstance(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            switch (phase){
                case PERFORM -> {
                    ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(performer);
                    CreamStarterData data = stack.get(SteelComponents.CREAM_STARTER);
                    if(data != null){
                        if(!data.isHealing()){
                            if(!level().isClientSide){
                                double speed = performer.position().multiply(1,0,1).distanceTo(prevPos)*1.2;
                                MeatHarmEntity meatHarm = new MeatHarmEntity(performer,level());
                                if(data.getEffect() != ItemStack.EMPTY){
                                    meatHarm.setItem(data.getEffect());
                                }
                                meatHarm.shootFromRotation(performer,Math.round(speed)+.4F,.5F);
                                if(data.getEffect().getItem() instanceof PotionItem){
                                    meatHarm.setItem(data.getEffect());
                                }
                                level().addFreshEntity(meatHarm);

                            }
                        }else {
                            if(!level().isClientSide) {
                                double speed = performer.position().multiply(1,0,1).distanceTo(prevPos)*1.2;
                                MeatHealEntity healEntity = new MeatHealEntity(performer, level());
                                healEntity.shootFromRotation(performer,Math.round(speed)+.4F,.5F);
                                level().addFreshEntity(healEntity);
                            }
                        }
                        data.setMeat(Math.max(0,data.getMeat()-CreamStarterShotAbility.meatNeeded));
                        data.setMeatEffect(Math.max(0,data.getMeatEffect()-CreamStarterShotAbility.meatNeeded));
                        if(!level().isClientSide){
                            if(data.getUser().isPresent()){
                                Entity owner = ((ServerLevel) level()).getEntity(data.getUser().get());
                                if(owner instanceof LivingEntity user){
                                    user.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                                    if(StandPower.get(user) != null && StandPower.get(user).hasPower()){
                                        StandPower.get(user).consumeStamina(5,false);
                                    }
                                }
                            }
                        }else {
                            level().playLocalSound(performer, ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(performer)),performer.getSoundSource(),1,1);
                        }
                    }
                }
                case RECOVERY -> {
                    if(performer instanceof Player player){
                        player.getCooldowns().addCooldown(AddonItems.CREAM_STARTER.get(),20);
                    }
                }

                default -> {

                }
            }
            prevPos = performer.position().multiply(1,0,1);
        }

        @Override
        public void onKeyRelease(LivingEntity user) {
            if (phase == ActionPhase.PERFORM) {
                if (performer instanceof Player player) {
                    float ratio = curPhaseTick / curPhaseLength;
                    player.getCooldowns().addCooldown(AddonItems.CREAM_STARTER.get(), Math.round(20 * ratio));
                    setPhaseStart(ActionPhase.RECOVERY);
                    syncPhaseChanges();
                }
            }
        }
    }


    @Override
    public int meatNeeded() {
        return meatNeeded;
    }
}
