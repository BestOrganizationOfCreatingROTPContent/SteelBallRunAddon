package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDamageType;
import com.github.standobyte.jojo.init.ModSoundEvents;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.netcode.SyncType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class InfiniteRotationBarrageAbility extends TuskAbility {
    public InfiniteRotationBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, InfiniteRotationBarrage::new);
        setDefaultPhaseLength(ActionPhase.WINDUP,4);
        setDefaultPhaseLength(ActionPhase.PERFORM,60);
        setDefaultPhaseLength(ActionPhase.RECOVERY,8);
    }

    @Override
    public int requiredAct() {
        return 3;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        return ActionAnimIdentifier.getOrCreate("barrage");
    }

    public static void unleash(LivingEntity user, @Nullable Entity targetEntity, @Nullable BlockPos targetBlock, Vec3 dir) {

        if (StandPower.get(user) == null) return;
        if (!StandPower.get(user).isSummoned()) {
            ((EntityStandType) StandPower.get(user).getPowerType()).summon(user, StandPower.get(user));
        }
        StandEntity stand = StandPower.get(user).getSummonedStandEntity();
        if (stand == null) return;

        InfiniteRotationBarrage barrage = (InfiniteRotationBarrage) ((EntityActionType) StandPower.get(user).getAbility("infinite_rotation_barrage")).initActionOnAbilityUse(user.level(), user, stand, null);
        if (barrage == null) return;
        barrage.targetEntity = targetEntity;
        barrage.targetBlock = targetBlock;
        barrage.dir = dir.normalize();
        stand.setCanFollowUser(false);
        stand.setDeltaMovement(Vec3.ZERO);
        barrage.placeStand(stand);
        LivingComponentAction.getComponent(stand).setAction(barrage, user, SyncType.TRACKING_AND_SELF);
    }

    @SubscribeEvent
    public static void keepStandAtTarget(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof StandEntity && !event.getEntity().level().isClientSide()
                && ((StandEntity) event.getEntity()).getCurStandAction() instanceof InfiniteRotationBarrage) {
            ((InfiniteRotationBarrage) ((StandEntity) event.getEntity()).getCurStandAction()).placeStand((StandEntity) event.getEntity());
        }
    }

    public static class InfiniteRotationBarrage extends EntityActionInstance {
        @Nullable Entity targetEntity;
        @Nullable BlockPos targetBlock;
        Vec3 dir = Vec3.ZERO;

        public InfiniteRotationBarrage(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {

            if (!level().isClientSide() && phase == ActionPhase.PERFORM && curPhaseTick % 2 == 0) {
                StandEntity stand = (StandEntity) performer;
                if (targetEntity != null) {
                    if (!targetEntity.isAlive()) {
                        startRecovery();
                        return;
                    }
                    Vec3 center = targetEntity.getBoundingBox().getCenter();
                    targetEntity.invulnerableTime = 0;
                    // closed beta: DamageSourceModified can mute hurt sound / camera tilt for hit
                    targetEntity.hurt(new DamageSource(DamageUtil.type(level(), AddonDamageType.INFINITE_ROTATION), stand, getPowerUser()), 2F);
                    ((ServerLevel) level()).sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z, 6, 0.3, 0.3, 0.3, 0.2);
                    StandUtil.broadcastSound((ServerLevel) level(), center, ModSoundEvents.STAND_PUNCH_LIGHT, true, StandPower.get(getPowerUser()), stand.getSoundSource(), 1, 1);
                } else if (targetBlock != null) {
                    BlockState state = level().getBlockState(targetBlock);
                    if (!state.isAir()) {
                        level().destroyBlock(targetBlock, state.getDestroySpeed(level(), targetBlock) >= 0 && !isUserCreative(), stand);
                        ((ServerLevel) level()).sendParticles(ParticleTypes.CRIT, targetBlock.getX() + 0.5, targetBlock.getY() + 0.5, targetBlock.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.2);
                        StandUtil.broadcastSound((ServerLevel) level(), Vec3.atCenterOf(targetBlock), ModSoundEvents.STAND_PUNCH_LIGHT, true, StandPower.get(getPowerUser()), stand.getSoundSource(), 1, 1);
                    }
                    BlockPos nextPos = BlockPos.containing(Vec3.atCenterOf(targetBlock).add(dir));
                    if (nextPos.equals(targetBlock)) {
                        targetBlock = targetBlock.relative(Direction.getNearest(dir.x, dir.y, dir.z));
                    } else {
                        targetBlock = nextPos;
                    }
                }
            }
        }

        void placeStand(StandEntity stand) {
            Vec3 lookAt = null;
            Vec3 standPos = null;
            if (targetEntity != null) {
                lookAt = targetEntity.getBoundingBox().getCenter();
                Vec3 flatDir = new Vec3(dir.x, 0, dir.z);
                if (flatDir.lengthSqr() < 0.0001) {
                    flatDir = stand.getLookAngle().multiply(1, 0, 1).normalize();
                } else {
                    flatDir = flatDir.normalize();
                }
                standPos = targetEntity.position().subtract(flatDir.scale(targetEntity.getBbWidth() / 2 + 0.9));
            } else if (targetBlock != null) {
                lookAt = Vec3.atCenterOf(targetBlock);
                standPos = Vec3.atCenterOf(targetBlock).subtract(dir.scale(1.6)).subtract(0, stand.getEyeHeight(), 0);
            }
            if (standPos == null) return;

            stand.setPos(standPos);
            stand.setDeltaMovement(Vec3.ZERO);
            double d0 = lookAt.x - stand.getEyePosition().x;
            double d1 = lookAt.y - stand.getEyePosition().y;
            double d2 = lookAt.z - stand.getEyePosition().z;
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            stand.setYRot((float) (Math.toDegrees(Math.atan2(-d0, d2))));
            stand.setXRot((float) (-Math.toDegrees(Math.atan2(d1, d3))));
            stand.setYHeadRot((float) (Math.toDegrees(Math.atan2(-d0, d2))));
            stand.setYBodyRot((float) (Math.toDegrees(Math.atan2(-d0, d2))));
        }

        @Override
        public void onActionCleared(@Nullable EntityActionInstance newAction) {
            if (!level().isClientSide()) {
                ((StandEntity) performer).setCanFollowUser(true);
                ((StandEntity) performer).retract();
            }
        }
    }
}