package com.bocrc.ripples_balls.jojoimp.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.SteelComponents;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.Moveset;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.hitboxes.OrientedBoundingBox;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FillEntitiesAction extends CreamStarterAbility{
    @Nullable
    public static LivingEntity target;


    public FillEntitiesAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,FillEntities::new);
        this.usageGroup = AbilityUsageGroup.SPECIAL;
        setDefaultPhaseLength(ActionPhase.WINDUP,2);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,2);
    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        if (super.checkConditions(context) == ConditionCheck.POSITIVE) {
            LivingEntity user = context.getUser();

            Vec3 lookVec = user.getLookAngle();
            Vec3 startPos = user.getEyePosition();
            double distance = 3.0;
            Vec3 endPos = startPos.add(lookVec.scale(distance));
            AABB searchBox = user.getBoundingBox().inflate(distance).move(lookVec.scale(distance * 0.5));

            EntityHitResult result = ProjectileUtil.getEntityHitResult(user, startPos, endPos, searchBox,
                    entity -> entity != user && entity instanceof LivingEntity, distance * distance);

            if (result != null && result.getEntity() instanceof LivingEntity living) {
                target = living;
                return ConditionCheck.POSITIVE;
            } else {
                target = null;
            }
        }
        return ConditionCheck.NEGATIVE;
    }


    public static class FillEntities extends EntityActionInstance{

        public FillEntities(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if(phase == ActionPhase.PERFORM){
                if(FillEntitiesAction.target != null){
                    ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(performer);
                    if(!stack.isEmpty()){
                        CreamStarterData data = stack.get(SteelComponents.CREAM_STARTER);
                        if(data != null && data.getMeat() < CreamStarterItem.MAX_AMMO){
                            data.setMeat(Math.round(Math.min(data.getMeat()+2*FillEntitiesAction.target.getHealth(), CreamStarterItem.MAX_AMMO)));
                            if(performer.level().isClientSide){
                                performer.level().playLocalSound(performer,
                                        ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.ABSORB.get(), StandPower.get(performer)),performer.getSoundSource(),1,1);
                            }else {
                                performer.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                                if(Math.random() < .3){
                                    target.hurt(performer.damageSources().generic(),1F);
                                }
                            }
                        }
                    }

                }
            }
        }
    }

}
