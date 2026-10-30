package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities.ChargeSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.github.standobyte.jojo.adventure.npc.ai.NpcCombatAiPrototype;
import com.github.standobyte.jojo.adventure.npc.ai.player_crutch._MobAIVanillaClassesHelper;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.AbilityInput;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInputState;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojoimpl.stands.theworld.timestop.TimeStopEffect;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

public class SpinRangedCombatAI extends NpcCombatAiPrototype {

    public SpinRangedCombatAI(LivingEntity entity, SpinData spin) {
        super(entity);
        this.spin = spin;
    }

    private final SpinData spin;

    public static boolean isWithinRangedAttackRange(LivingEntity attacker, LivingEntity target) {
        Entity entity = attacker.getVehicle();
        AABB aabb;
        if (entity != null) {
            AABB aabb1 = entity.getBoundingBox();
            AABB aabb2 = attacker.getBoundingBox();
            aabb = new AABB(
                    Math.min(aabb2.minX, aabb1.minX),
                    aabb2.minY,
                    Math.min(aabb2.minZ, aabb1.minZ),
                    Math.max(aabb2.maxX, aabb1.maxX),
                    aabb2.maxY,
                    Math.max(aabb2.maxZ, aabb1.maxZ));
        } else {
            aabb = attacker.getBoundingBox();
        }
        double attackReach = 16;
        AABB attackBoundingBox = aabb.inflate(attackReach, 0.0, attackReach);

        return attackBoundingBox.intersects(target.getHitbox());
    }

    @Override
    public void tick() {
        checkAndPerformSpinRecharge(mainTarget);
        super.tick();
    }

    @Override
    public void tickAttackTarget(LivingEntity target) {
        LookControl lookControl = _MobAIVanillaClassesHelper.getLookControl(entity, _entityAsMob);
        Sensing sensing = _MobAIVanillaClassesHelper.getSensing(entity, _entityAsMob);
        lookControl.setLookAt(target, 30.0F, 30.0F);
        this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
        if ((this.followingTargetEvenIfNotSeen || sensing.hasLineOfSight(target))
                && this.ticksUntilNextPathRecalculation <= 0
                && (
                this.pathedTargetX == 0.0 && this.pathedTargetY == 0.0 && this.pathedTargetZ == 0.0
                        || target.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0
                        || this.entity.getRandom().nextFloat() < 0.05F
        )) {
            this.pathedTargetX = target.getX();
            this.pathedTargetY = target.getY();
            this.pathedTargetZ = target.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.entity.getRandom().nextInt(7);
            PathNavigation navigation = _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob);
            double d0 = this.entity.distanceToSqr(target);
            if (this.canPenalize) {
                this.ticksUntilNextPathRecalculation += failedPathFindingPenalty;
                if (navigation.getPath() != null) {
                    Node finalPathPoint = navigation.getPath().getEndNode();
                    if (finalPathPoint != null && target.distanceToSqr(finalPathPoint.x, finalPathPoint.y, finalPathPoint.z) < 1)
                        failedPathFindingPenalty = 0;
                    else
                        failedPathFindingPenalty += 10;
                } else {
                    failedPathFindingPenalty += 10;
                }
            }
            if (d0 > 1024.0) {
                this.ticksUntilNextPathRecalculation += 10;
            } else if (d0 > 256.0) {
                this.ticksUntilNextPathRecalculation += 5;
            }

            boolean stayInPlace = isWithinRangedAttackRange(entity, target);
            if (stayInPlace) {
                navigation.moveTo((Path) null, this.speedModifier);
            } else if (!navigation.moveTo(target, this.speedModifier)) {
                this.ticksUntilNextPathRecalculation += 15;
            }
        }

        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
        if (isWithinMeleeAttackRange(entity, target)) this.checkAndPerformAttack(target);
        else if (isWithinRangedAttackRange(entity, target)) this.checkAndPerformRangedAttack(target);
    }

    protected boolean canUseAbility(Ability ability, LivingEntity target) {
        AbilityUsageContext ctxInstance = new AbilityUsageContext();
        ctxInstance.power = PlayerPower.get(entity);
        ctxInstance.isFrozenInTime = TimeStopEffect.getIsFrozenInTime(entity);
        return ability.checkConditions(ctxInstance) == ConditionCheck.POSITIVE;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.canPerformAttack(target) && this.entity instanceof SpinMaster spinMaster) {
            this.resetAttackCooldown();
            this.entity.swing(InteractionHand.MAIN_HAND);
            Ability spinPush = PlayerPower.get(spinMaster).getAbility("spin_push");
            if (canUseAbility(spinPush, target))
                AbilityInput.keyPressMob(spinPush, this.entity, null, InputMethod.CLICK);
        }
    }

    protected boolean canPerformRangedAttack(LivingEntity target) {
        return this.isTimeToAttack() && isWithinRangedAttackRange(this.entity, target) && _MobAIVanillaClassesHelper.getSensing(this.entity, _entityAsMob).hasLineOfSight(target);
    }

    protected void checkAndPerformRangedAttack(LivingEntity target) {
        if (this.canPerformRangedAttack(target) && this.entity instanceof SpinMaster spinMaster) {
            this.resetAttackCooldown();
            Ability ballThrow = PlayerPower.get(spinMaster).getAbility("throw_ball");
            Ability projectileThrow = PlayerPower.get(spinMaster).getAbility("throw_projectile");

            if (canUseAbility(ballThrow, target)) {
                AbilityInput.keyPressMob(ballThrow, this.entity, null, InputMethod.CLICK);
            }
            else if (canUseAbility(projectileThrow, target)) {
                AbilityInput.keyPressMob(projectileThrow, this.entity, null, InputMethod.CLICK);
            }

        }
    }

    private boolean shouldKeepCharging(LivingEntity target, ItemSpinCharge mainHand, ItemSpinCharge offHand) {
        if (target == null) {
            return spin.getSpinCharge(mainHand, offHand) < spin.getMaxSpinCharge(mainHand, offHand);
        }
        return (mainHand != null && mainHand.getSpinCharge() < mainHand.getMaxSpinCharge() / 2)
                || (offHand != null && offHand.getSpinCharge() < offHand.getMaxSpinCharge() / 2)
                || spin.getSpinCharge(null, null) < 0;
    }

    private EntityActionInputState.HeldInputEntry heldAbility = null;

    protected void checkAndPerformSpinRecharge(LivingEntity target) {
        if (entity instanceof SpinMaster spinMaster) {
            ChargeSpinAbility chargeSpin = (ChargeSpinAbility) PlayerPower.get(spinMaster).getAbility("charge_spin");
            ItemStack mainHandBall = entity.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack offHandBall = entity.getItemInHand(InteractionHand.OFF_HAND);
            ItemSpinCharge mainHandBallSpinCharge = SpinUtil.getOrCreateStackSpinCharge(mainHandBall);
            ItemSpinCharge offHandBallSpinCharge = SpinUtil.getOrCreateStackSpinCharge(offHandBall);
            if (shouldKeepCharging(target, mainHandBallSpinCharge, offHandBallSpinCharge)) {
                EntityActionInputState.HeldInputEntry heldAbility =
                        AbilityInput.keyPressMob(chargeSpin, this.entity, null, InputMethod.HOLD);
                if (heldAbility != null) this.heldAbility = heldAbility;
            } else {
                if (heldAbility != null && heldAbility.action instanceof ChargeSpinAbility.ChargeSpin)
                    AbilityInput.keyRelease(heldAbility.keyId, entity);
            }
        }
    }

    protected void checkAndPerformDefence(LivingEntity target) {
        if (this.canPerformAttack(target) && this.entity instanceof SpinMaster spinMaster) {
            this.resetAttackCooldown();
            this.entity.swing(InteractionHand.MAIN_HAND);
            AbilityInput.keyPressMob(PlayerPower.get(spinMaster).getAbility("spin_push"), this.entity, null, InputMethod.CLICK);
        }
    }
}
