package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MountDashAbility extends SpinActionAbility {
    public MountDashAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, MountDashAbility.HorseDash::new);
        cooldown = 200;
        setDefaultPhaseLength(ActionPhase.PERFORM, 20);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if(context.getUser().getVehicle() instanceof Saddleable){
            return super.checkSpecificConditions(context);
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class HorseDash extends SpinAction {
        private float yRot;
        private Vec3 lastPos;

        public HorseDash(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            yRot = performer.getYRot();
            if (!level().isClientSide) {
                LivingEntity vehicle = (LivingEntity) performer.getVehicle();
                vehicle.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, performer instanceof Player ? 100 : 20, 3, false, false, false));
                ((SpinActionAbility) this.ability).gainSpinMastery(performer, 1f);
            }
        }

        @Override
        public void actionTick() {
            if (phase == ActionPhase.PERFORM && performer.getVehicle() instanceof LivingEntity vehicle) {
                double d0 = -Mth.sin(yRot * Mth.DEG_TO_RAD);
                double d1 = Mth.cos(yRot * Mth.DEG_TO_RAD);
                if (vehicle.isControlledByLocalInstance() && getPhaseTick() < 8) {
                    vehicle.setDeltaMovement(d0 * 1.2, vehicle.getDeltaMovement().y, d1 * 1.2);
                }
                if (!level().isClientSide) {
                    double speed = 0;
                    if (lastPos != null) {
                        speed = vehicle.position().subtract(lastPos).horizontalDistance();
                    }
                    lastPos = vehicle.position();

                    AABB aabb = vehicle.getBoundingBox().expandTowards(d0 * 1.5, 0, d1 * 1.5);
                    for (int k = 0; k < 2; k++) {
                        double forward = vehicle.getBbWidth() / 2 + 0.5 + k;
                        for (int i = -1; i < 2; i++) {
                            for (int j = 0; j < 3; j++) {
                                BlockPos pos = BlockPos.containing(vehicle.getX() + d0 * forward - d1 * i, vehicle.getY() + 0.5 + j, vehicle.getZ() + d1 * forward + d0 * i);
                                BlockState state = level().getBlockState(pos);
                                if (state.getBlock() instanceof TransparentBlock || state.getBlock() instanceof IronBarsBlock || state.getBlock() instanceof LeavesBlock || state.getBlock() instanceof BushBlock
                                        || state.getBlock() instanceof CactusBlock || state.getBlock() instanceof BambooStalkBlock || state.getBlock() instanceof BambooSaplingBlock || state.getBlock() instanceof SugarCaneBlock
                                        || state.getBlock() instanceof VineBlock || state.getBlock() instanceof CocoaBlock || state.getBlock() instanceof WebBlock || state.getBlock() instanceof SnowLayerBlock
                                        || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)) {
                                    if (!state.is(Blocks.IRON_BARS) && state.getFluidState().isEmpty()) {
                                        level().destroyBlock(pos, true, performer);
                                    }
                                }
                            }
                        }
                    }

                    if (speed > 0.2) {
                        for (Entity entity : level().getEntities(vehicle, aabb.inflate(0.3))) {
                            if (entity instanceof LivingEntity target && target.isAlive() && !vehicle.hasPassenger(target)) {
                                if (target.hurt(vehicle.damageSources().mobAttack(performer), 4 + (float) speed * 6)) {
                                    target.knockback(1 + speed, -d0, -d1);
                                    target.hurtMarked = true;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
