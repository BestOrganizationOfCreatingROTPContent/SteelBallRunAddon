package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionOBB;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import net.minecraft.world.entity.player.Player;
import com.github.standobyte.jojo.subsystems.hitboxes.ExtendableOBB;
import com.github.standobyte.jojo.subsystems.hitboxes.OBBCollisionUtil;
import com.github.standobyte.jojo.subsystems.hitboxes.OrientedBoundingBox;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

public class CatchThePunchAbility extends CatchTheAbility{
    public CatchThePunchAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId,PunchRain::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 16);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 12);
    }

    public static class PunchRain extends EntityActionInstance implements ActionOBB {
        private ExtendableOBB box;
        private Entity target;
        public PunchRain(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            float lifespan = phasesLength.getFloat(ActionPhase.PERFORM)+ phasesLength.getFloat(ActionPhase.BUTTON_CHARGE);
            OrientedBoundingBox obb = new OrientedBoundingBox(new Vec3(0, 1.35, 0), 0.25d, 0.25d, 1d, getPerformer().getYRot(), getPerformer().getXRot());
            this.box = new ExtendableOBB(obb, .92F, (int) lifespan, 0, new Vec3(0, 1.35, 0));
        }

        @Override
        public void actionTick(){
            if(extendableOBB() != null){
                Vec3 pos = getPerformer().position();
                Vec3 offset = new Vec3(0.0, 1.5, 0)
                        .yRot(-getPerformer().yBodyRot * MathUtil.DEG_TO_RAD);
                this.extendableOBB().updatePosition(level(), pos, offset, getPerformer().getXRot(), getPerformer().getYRot());
                if(getPhase() == ActionPhase.BUTTON_CHARGE){
                    Vec3 endPos = this.extendableOBB().rotatableHitbox().center.add(getPerformer().getLookAngle().scale(extendableOBB().rotatableHitbox().extent.length()));
                    HitResult result = level().clip(new ClipContext(extendableOBB().rotatableHitbox().center, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
                    if (!level().isClientSide() && !level().isRainingAt(BlockPos.containing(endPos))){
                        setPhaseStart(ActionPhase.RECOVERY);
                        syncPhaseChanges();
                    }
                    else if (!level().isClientSide()){
                        OBBCollisionUtil.getEntitiesInOBB(level(), this.extendableOBB().rotatableHitbox(),
                                entity -> entity != getPerformer() && entity != getPowerUser() && entity.isAlive() && entity.distanceToSqr(endPos)<4
                                && !(entity instanceof StandEntity stand && stand.getUser() == performer)
                                && performer.hasLineOfSight(entity)
                        ).stream().findFirst().ifPresent(entity -> {
                            ItemStack stack = performer.getItemInHand(InteractionHand.MAIN_HAND);
                            StandPower standPower = StandPower.get(performer);
                            float f = standPower != null && standPower.getPowerType() != null
                                    ? StandStatFormulas.getHeavyAttackDamage(standPower.getPowerType().getStandStats().power()) * .7F
                                    : 4;
                            f = Math.max(f, (float) performer.getAttributeValue(Attributes.ATTACK_DAMAGE));
                            DamageSource damagesource = performer instanceof Player player? performer.damageSources().playerAttack(player): performer.damageSources().mobAttack(performer);
                            f = EnchantmentHelper.modifyDamage((ServerLevel) level(), stack, entity, damagesource, f);
                            if(entity.hurt(damagesource, f) && standPower != null){
                                standPower.addExp(.1F);
                            }
                            setPhaseStart(ActionPhase.PERFORM);
                            syncPhaseChanges();
                            this.extendableOBB().forceRetract(level(),performer,id);
                        });
                    }
                    if (result instanceof BlockHitResult blockHitResult){
                        BlockState blockCollision = OBBCollisionUtil.getCollidingBlock(level(), blockHitResult.getBlockPos());
                        if(blockCollision != null){
                            if(!blockCollision.getCollisionShape(level(),blockHitResult.getBlockPos()).isEmpty()){
                                setPhaseStart(ActionPhase.RECOVERY);
                                syncPhaseChanges();
                            }
                        }
                    }

                }
                this.extendableOBB().tick();
            }



        }

        @Override
        public void actionPerformStart() {
            if(target == null){
                if(this.extendableOBB() != null){
                    this.extendableOBB().forceRetract(level(),performer,this.id);
                }
            }else {


            }

        }



        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if(newPhase == ActionPhase.RECOVERY){
                this.extendableOBB().forceRetract(level(),performer,id);
            }
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.BUTTON_CHARGE) return;
            setPhaseStart(ActionPhase.PERFORM);
            syncPhaseChanges();
        }

        @Override
        public ExtendableOBB extendableOBB() {
            return box;
        }
    }

}
