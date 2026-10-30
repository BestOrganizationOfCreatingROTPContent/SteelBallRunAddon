package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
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

    public static class SpinningProjectileThrow extends EntityActionInstance {
        public SpinningProjectileThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (mainHandItem.getItem() instanceof ProjectileItem) {
                if (!level().isClientSide) {
                    int id = rightHanded ? 1 : 2;
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), id));
                }
            } else if (offHandItem.getItem() instanceof ProjectileItem) {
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
            if (mainHandItem.getItem() instanceof ProjectileItem projectileItem) {
                ItemStack copyOfItem = mainHandItem.copy();
                projectile = projectileItem.asProjectile(level(), performer.getEyePosition(), copyOfItem, Direction.UP);
                mainHandItem.shrink(1);

            } else if (offHandItem.getItem() instanceof ProjectileItem projectileItem) {
                ItemStack copyOfItem = offHandItem.copy();
                projectile = projectileItem.asProjectile(level(), performer.getEyePosition(), copyOfItem, Direction.UP);
                offHandItem.shrink(1);
            }
            if (projectile != null) {
                projectile.moveTo(performer.getEyePosition());
                if (performer instanceof Mob mob && mob.getTarget() != null) {
                    double d0 = mob.getTarget().getX() - mob.getX();
                    double d1 = mob.getTarget().getY(0.125f) - projectile.getY();
                    double d2 = mob.getTarget().getZ() - mob.getZ();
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
