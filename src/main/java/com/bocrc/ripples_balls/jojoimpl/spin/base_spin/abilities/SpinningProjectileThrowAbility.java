package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.AvailableAbilities;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer.BufferingState;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

public class SpinningProjectileThrowAbility extends SpinActionAbility {
    public SpinningProjectileThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SpinningProjectileThrow::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP, 5);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }

    private static boolean isThrowable(ItemStack stack) {
        return stack.getItem() instanceof ProjectileItem && !(stack.getItem() instanceof SteelBallItem);
    }

    @Override
    public Ability replaceWithSubAbility(Power<?> context, AvailableAbilities abilities) {
        if (context.getUser().getMainHandItem().getItem() instanceof SteelBallItem
                || context.getUser().getOffhandItem().getItem() instanceof SteelBallItem) {
            return abilities.getContextVariation("throw_ball");
        }
        return super.replaceWithSubAbility(context, abilities);
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, BufferingState.clickOnly());
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        if (!isThrowable(power.getUser().getMainHandItem()) && !isThrowable(power.getUser().getOffhandItem())) return ConditionCheck.NEGATIVE;
        return super.checkSpecificConditions(power);
    }

    public static class SpinningProjectileThrow extends SpinAction {
        public SpinningProjectileThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (isThrowable(mainHandItem)) {
                if (!level().isClientSide) {
                    int id = rightHanded ? 1 : 2;
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), id));
                }
            } else if (isThrowable(offHandItem)) {
                if (!level().isClientSide) {
                    int id = rightHanded ? 2 : 1;
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), id));
                }
            }
        }

        @Override
        public void actionPerformStart() {
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            Projectile projectile = null;
            if (isThrowable(mainHandItem) && mainHandItem.getItem() instanceof ProjectileItem projectileItem) {
                ItemStack copyOfItem = mainHandItem.copy();
                projectile = projectileItem.asProjectile(level(), performer.getEyePosition(), copyOfItem, Direction.UP);
                mainHandItem.shrink(1);

            } else if (isThrowable(offHandItem) && offHandItem.getItem() instanceof ProjectileItem projectileItem) {
                ItemStack copyOfItem = offHandItem.copy();
                projectile = projectileItem.asProjectile(level(), performer.getEyePosition(), copyOfItem, Direction.UP);
                offHandItem.shrink(1);
            }
            if (projectile != null) {
                projectile.moveTo(performer.getEyePosition());
                if (performer instanceof Mob mob && mob.getTarget() != null) {
                    double ticks = Math.min(Math.sqrt(Math.pow(mob.getTarget().getX() - mob.getX(), 2) + Math.pow(mob.getTarget().getZ() - mob.getZ(), 2)) / 1.5, 20);
                    double d0 = mob.getTarget().getX() + (mob.getTarget().getX() - mob.getTarget().xo) * ticks - mob.getX();
                    double d1 = mob.getTarget().getY(0.125f) - projectile.getY();
                    double d2 = mob.getTarget().getZ() + (mob.getTarget().getZ() - mob.getTarget().zo) * ticks - mob.getZ();
                    double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                    projectile.shoot(d0, d1 + d3 * 0.2, d2, 1.5f, 1.0f);
                    performer.lookAt(EntityAnchorArgument.Anchor.FEET, mob.getTarget().position());
                } else {
                    shootFromRotation(projectile, performer, 1.5F, 1.0F);
                }
                level().addFreshEntity(projectile);
            }
        }

        private void shootFromRotation(Projectile projectile, Entity shooter, float velocity, float inaccuracy) {
            projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot(), 0, velocity, inaccuracy);
        }


        @Override
        public void actionTick() {
            if (getActionTicksLeft() == 0 && phase == ActionPhase.RECOVERY) {
                if (getActionTicksLeft() == 0) {
                    if (!level().isClientSide) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), 0));
                    }
                }
            }
        }
    }
}
