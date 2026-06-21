package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatDeformEntity;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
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

public class DeformTargetAbility extends CreamStarterAbility{
    public static int meatNeeded = 3;
    public DeformTargetAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DeformTarget::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 5);
        setDefaultPhaseLength(ActionPhase.PERFORM, 5);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }


    public static class DeformTarget extends EntityActionInstance {
        private Vec3 prevPos;
        public DeformTarget(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if(phase == ActionPhase.PERFORM){
                ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(performer);
                CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
                if(data != null) {
                    data.setMeat(Math.max(0,data.getMeat()-CreamStarterShotAbility.meatNeeded));
                    data.setMeatEffect(Math.max(0,data.getMeatEffect()-CreamStarterShotAbility.meatNeeded));
                    if (!level().isClientSide) {
                        double speed = performer.position().multiply(1, 0, 1).distanceTo(prevPos) * 1.2;
                        MeatDeformEntity meatHarm = new MeatDeformEntity(performer, level());
                        RipplesAddon.getLogger().debug("effect {}", data.getEffect());
                        if (data.getEffect().getItem() instanceof PotionItem) {
                            ItemStack itemStack = new ItemStack(Items.POTION);
                            PotionContents meatPotion = itemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                            PotionContents potioncontents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                            potioncontents.forEachEffect(mobEffectInstance -> {
                                meatPotion.withEffectAdded(new MobEffectInstance(mobEffectInstance.getEffect(), mobEffectInstance.getDuration() / 60, mobEffectInstance.getAmplifier()));
                            });
                            itemStack.set(DataComponents.POTION_CONTENTS, meatPotion);
                            meatHarm.setItem(itemStack);
                        }
                        meatHarm.shootFromRotation(performer, Math.round(speed) + .4F, .5F);
                        level().addFreshEntity(meatHarm);
                        if (data.getUser().isPresent()) {
                            Entity owner = ((ServerLevel) level()).getEntity(data.getUser().get());
                            if (owner instanceof LivingEntity user) {
                                user.setData(AddonDataAttachmentTypes.MEAT, data.getMeat());
                                StandPower stand = StandPower.get(user);
                                if (stand != null && StandPower.get(user).hasPower()) {
                                    stand.consumeStamina(7.5F, false);
                                    if(!level().isClientSide){
                                        stand.addExp(.15F);
                                    }
                                }
                            }
                        }
                    } else {
                        level().playLocalSound(performer, ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(performer)), performer.getSoundSource(), 1, 1);
                    }
                }
            }
            prevPos = performer.position().multiply(1,0,1);
        }

        @Override
        public void onKeyRelease(LivingEntity user) {
            if (phase != ActionPhase.RECOVERY) {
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
