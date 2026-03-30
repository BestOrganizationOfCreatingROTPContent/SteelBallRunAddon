package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityLingeringSoundInstance;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class SelfDeformAction extends CreamStarterAbility{
    private static final float angle = 75;

    public SelfDeformAction(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SelfDeform::new);
        usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 15);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }

    @Override
    public ConditionCheck checkConditions(Power<?> context) {
        if(super.checkConditions(context) == ConditionCheck.POSITIVE){
            LivingEntity user = context.getUser();
            Level level = user.level();
            Vec3 to = user.getLookAngle().normalize().scale(3);
            BlockHitResult result =  HitResultUtil.clipBlocks(new ClipContext(user.getEyePosition(), user.getEyePosition().add(to) , ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.of(user)), level);

            return rightAngleAndTarget(result.getBlockPos(), user) && hasFreeSpace(level,getTargetBlock(user,result.getBlockPos()))?
                    ConditionCheck.POSITIVE:ConditionCheck.NEGATIVE;

        }
        return ConditionCheck.NEGATIVE;
    }



    public static class SelfDeform extends EntityActionInstance {
        protected float buttonChargeRatio;
        public SelfDeform(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onButtonStopHold() {
            switch (getPhase()) {
                case BUTTON_CHARGE -> {
                    phasesLength.put(ActionPhase.WINDUP, 0f);
                    syncPhaseChanges();
                }
                case WINDUP -> {
                    setPhaseStart(ActionPhase.PERFORM);
                    syncPhaseChanges();
                }
                default -> {}
            }
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if (getPhase() == ActionPhase.BUTTON_CHARGE && newPhase != ActionPhase.BUTTON_CHARGE) {
                this.buttonChargeRatio = getPhaseRatio();
            }
        }

        @Override
        public void actionTick() {
            if(phase == ActionPhase.RECOVERY){
                StandPower power = StandPower.get(performer);
                if(power != null){
                    EntityLingeringSoundInstance sound = new EntityLingeringSoundInstance(ClientsideSoundsHelper.withStandSkin(
                            AddonSoundEvents.SPRAY.get(), power),
                            performer.getSoundSource(), 1, 1, performer, level());
                    ClientsideSoundsHelper.playNonVanillaClassSound(sound);
                }
            }
        }

        @Override
        public void actionPerformStart() {
            if(!level().isClientSide){
                Vec3 to = performer.getLookAngle().normalize().scale(3);

                BlockHitResult result =  HitResultUtil.clipBlocks(new ClipContext(performer.getEyePosition(),  performer.getEyePosition().add(to), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.of(performer)), level());
                BlockPos target = coolerGetTargetBlock(performer,result.getBlockPos());
                Vec3 vector3d =  Vec3.atCenterOf(target);
                float delta = 0;
                if(level().getBlockState(result.getBlockPos().below()).getBlock() instanceof FenceBlock || level().getBlockState(result.getBlockPos().below()).getBlock() instanceof WallBlock){
                    delta +=.5F;
                }
                performer.teleportTo(vector3d.x, vector3d.y+delta,vector3d.z);
                StandPower stand = StandPower.get(performer);
                if(stand != null && StandPower.get(performer).hasPower()){
                    stand.consumeStamina(50,false);
                    stand.addExp(.15F);
                }
                if(level().getBlockState(target.above()).isSolid()){
                    performer.setPose(Pose.CROUCHING);
                }else {

                }
            }



        }
    }

    private boolean rightAngleAndTarget(BlockPos blockPos, LivingEntity user){
        return isVertical(user,blockPos) || isHorizontal(user,blockPos);
    }

    private boolean isHorizontal(LivingEntity user, BlockPos blockPos){
        boolean horizontal = false;
        if(Math.abs(user.getViewXRot(1))<angle){
            switch (Direction.fromYRot(user.getViewYRot(1))){
                case EAST: case WEST: case NORTH: case SOUTH: horizontal = true;
                    break;
            }
        }
        return user.level().getBlockState(blockPos).is(AddonTags.Blocks.CS_HORIZONTAL) && horizontal;
    }

    private static boolean isVertical(LivingEntity user, BlockPos blockPos){
        boolean vertical = Math.abs(user.getViewXRot(1))>angle;
        return user.level().getBlockState(blockPos).is(AddonTags.Blocks.CS_VERTICAL) && vertical;
    }

    private static BlockPos getTargetBlock(LivingEntity user, BlockPos blockPos){
        if(Math.abs(user.getViewXRot(1))<angle){
            switch (Direction.fromYRot(user.getViewYRot(1))){
                case SOUTH:return blockPos.south();
                case NORTH:return blockPos.north();
                case WEST: return blockPos.west();
                case EAST: return blockPos.east();
            }
        }else {
            if(user.getViewXRot(1)>0){
                return blockPos.below();
            }else {
                return blockPos.above();
            }
        }
        return blockPos;
    }

    private static BlockPos coolerGetTargetBlock(LivingEntity user, BlockPos blockPos){
        if(Math.abs(user.getViewXRot(1))<angle){
            switch (Direction.fromYRot(user.getViewYRot(1))){
                case SOUTH:return blockPos.south();
                case NORTH:return blockPos.north();
                case WEST: return blockPos.west();
                case EAST: return blockPos.east();
            }
        }else {
            if(user.getViewXRot(1)>0){
                return blockPos.below();
            }else {
                return blockPos.above(2);
            }
        }
        return blockPos;
    }

    private boolean hasFreeSpace(Level world, BlockPos blockPos){
        return !world.getBlockState(blockPos).blocksMotion() || world.getBlockState(blockPos).liquid();
    }

}
