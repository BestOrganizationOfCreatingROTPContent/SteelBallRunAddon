package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer.BufferingState;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

public class BallThrowAbility extends SpinActionAbility {
    public BallThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BallThrow::new);
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP, 5);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, BufferingState.clickOnly());
    }

    public static class BallThrow extends SpinAction {
        public BallThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (mainHandItem.getItem() instanceof SteelBallItem) {
                if (!level().isClientSide) {
                    int id = rightHanded ? 1 : 2;
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), id));
                }
            } else if (offHandItem.getItem() instanceof SteelBallItem) {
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
            SteelBallProjectile projectile = null;
            if (mainHandItem.getItem() instanceof SteelBallItem) {
                ItemStack copyOfBall = mainHandItem.copy();
                projectile = getProjectile(copyOfBall);
                mainHandItem.shrink(1);

            } else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemStack copyOfBall = offHandItem.copy();
                projectile = getProjectile(copyOfBall);
                offHandItem.shrink(1);
            }
            if (projectile != null) {
                projectile.moveTo(performer.getEyePosition());
                if (performer instanceof Mob mob && mob.getTarget() != null) {
                    LivingEntity target = mob.getTarget();
                    double d3 = Math.sqrt(Math.pow(target.getX() - projectile.getX(), 2) + Math.pow(target.getZ() - projectile.getZ(), 2));
                    double ticks = Math.min(d3 / 2.0, 20);
                    double d0 = target.getX() + (target.getX() - target.xo) * ticks - projectile.getX();
                    double d1 = target.getY(0.5) - projectile.getY();
                    double d2 = target.getZ() + (target.getZ() - target.zo) * ticks - projectile.getZ();
                    projectile.shoot(d0, d1 + 0.015 * ticks * ticks / 2, d2, 2.0f, 0.0f);
                    performer.lookAt(EntityAnchorArgument.Anchor.FEET, mob.getTarget().position());
                } else {
                    projectile.shootFromRotation(performer, 2.0F, 0.0F);
                }
                level().addFreshEntity(projectile);
                level().playSound(null, performer.getX(), performer.getEyeY(), performer.getZ(), AddonSoundEvents.STEEL_BALL_FLYING.get(),
                        SoundSource.PLAYERS, 1, 0.9F + performer.getRandom().nextFloat() * 0.2F);
            }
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

        public SteelBallProjectile getProjectile(ItemStack ballStack) {
            return new SteelBallProjectile(performer, level(), ballStack, SteelBallProjectile.BallThrow.BASE_THROW);
        }
    }
}
