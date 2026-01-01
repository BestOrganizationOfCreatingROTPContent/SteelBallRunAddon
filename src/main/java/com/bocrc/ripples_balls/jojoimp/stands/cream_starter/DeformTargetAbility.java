package com.bocrc.ripples_balls.jojoimp.stands.cream_starter;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.CreamStarterData;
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
import com.github.standobyte.jojo.util.hitboxes.OBBCollisionUtil;
import com.github.standobyte.jojo.util.hitboxes.OrientedBoundingBox;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;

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
                CreamStarterData data = stack.get(SteelComponents.CREAM_STARTER);
                if(data != null){
                    data.setMeat(Math.max(0,data.getMeat()-DeformTargetAbility.meatNeeded));
                }
                    if(!level().isClientSide){
                        double speed = performer.position().multiply(1,0,1).distanceTo(prevPos)*1.2;
                        MeatDeformEntity meatHarm = new MeatDeformEntity(performer,level());
                        meatHarm.shootFromRotation(performer,Math.round(speed)+.4F,.5F);
                        level().addFreshEntity(meatHarm);
                        if(data.getUser().isPresent()){
                            Entity owner = ((ServerLevel) level()).getEntity(data.getUser().get());
                            if(owner instanceof LivingEntity user){
                                user.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                                if(StandPower.get(user) != null && StandPower.get(user).hasPower()){
                                    StandPower.get(user).consumeStamina(7.5F,false);
                                }
                            }
                        }
                    }else {
                        level().playLocalSound(performer, ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(performer)),performer.getSoundSource(),1,1);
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
