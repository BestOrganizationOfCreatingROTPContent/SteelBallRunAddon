package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities.ChargeSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities.TightenSkinAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.github.standobyte.jojo.adventure.npc.NpcPlayerActions;
import com.github.standobyte.jojo.adventure.npc.ai.NpcCombatAiPrototype;
import com.github.standobyte.jojo.adventure.npc.ai.player_crutch._MobAIVanillaClassesHelper;
import com.github.standobyte.jojo.init.power.ModPlayerPowers;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.AbilityInput;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInputState;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojoimpl.stands.theworld.timestop.TimeStopEffect;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SpinRangedCombatAI extends NpcCombatAiPrototype {

    public SpinRangedCombatAI(LivingEntity entity, SpinData spin) {
        super(entity);
        this.spin = spin;
        this.followingTargetEvenIfNotSeen = true;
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
        AABB attackBoundingBox = aabb.inflate(attackReach, attackReach, attackReach);

        return attackBoundingBox.intersects(target.getHitbox());
    }

    private EntityActionInputState.HeldInputEntry heldTightenSkin = null;
    private int ticksWithoutRangedThreat = 0;
    private int dashCooldown = 0;

    @Override
    public void tick() {
        if (this._entityAsMob != null && this._entityAsMob.getTarget() == null && this.entity.tickCount % 20 == 0) {
            for (SpinMaster other : this.entity.level().getEntitiesOfClass(SpinMaster.class, this.entity.getBoundingBox().inflate(24), other -> other != this.entity && other.getTarget() != null)) {
                if (canAttackTarget(other.getTarget(), false)) {
                    setMainTarget(other.getTarget());
                    break;
                }
            }
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }

        boolean tighteningSkin = false;
        if (this.entity instanceof SpinMaster spinMaster) {
            if (spinMaster.shouldTightenSkin(this, mainTarget)) {
                this.ticksWithoutRangedThreat = 0;
                releaseChargeSpin();
                if (!(LivingComponentAction.getCurEntityAction(this.entity) instanceof TightenSkinAbility.TightenSkin)) {
                    EntityActionInputState.HeldInputEntry heldTightenSkin =
                            AbilityInput.keyPressMob(PlayerPower.get(spinMaster).getAbility("tighten_skin"), this.entity, null, InputMethod.HOLD);
                    if (heldTightenSkin != null) {
                        this.heldTightenSkin = heldTightenSkin;
                    }
                }
                tighteningSkin = true;
            } else if (heldTightenSkin != null) {
                this.ticksWithoutRangedThreat++;
                if (this.ticksWithoutRangedThreat < 10 && !this.isTimeToAttack()) {
                    tighteningSkin = true;
                } else {
                    if (LivingComponentAction.getCurEntityAction(this.entity) instanceof TightenSkinAbility.TightenSkin) {
                        AbilityInput.keyRelease(heldTightenSkin.keyId, entity);
                    }
                    this.heldTightenSkin = null;
                }
            }
        }
        if (!tighteningSkin) {
            checkAndPerformSpinRecharge(mainTarget);
        }
        super.tick();
    }

    @Override
    public boolean canAttackTarget(LivingEntity attackTarget, boolean ticking) {
        if (!ticking) return super.canAttackTarget(attackTarget, false);
        if (!attackTarget.isAlive() || !entity.canAttack(attackTarget) || entity.isAlliedTo(attackTarget)
                || attackTarget.isSpectator() || attackTarget instanceof Player player && player.isCreative()
                || entity.distanceToSqr(attackTarget) > 48 * 48) {
            return false;
        }
        if (_MobAIVanillaClassesHelper.getSensing(entity, _entityAsMob).hasLineOfSight(attackTarget)) {
            unseenTargetTicks = 0;
            return true;
        }
        return ++unseenTargetTicks <= 400;
    }

    @Override
    public LivingEntity findTarget() {
        LivingEntity monster = super.findTarget();
        List<LivingEntity> undead = entity.level().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(followRange, 4, followRange),
                target -> isVampireOrZombie(target) && canAttackTarget(target, false));
        if (monster != null) {
            undead.add(monster);
        }
        return entity.level().getNearestEntity(undead, TargetingConditions.forCombat().range(followRange), entity, entity.getX(), entity.getEyeY(), entity.getZ());
    }

    public static boolean isVampireOrZombie(LivingEntity entity) {
        PlayerPower power = PlayerPower.get(entity);
        return power != null && (power.getPowerType() == ModPlayerPowers.VAMPIRISM.get() || power.getPowerType() == ModPlayerPowers.ZOMBIE.get());
    }

    @Override
    public void tickAttackTarget(LivingEntity target) {
        LookControl lookControl = _MobAIVanillaClassesHelper.getLookControl(entity, _entityAsMob);
        Sensing sensing = _MobAIVanillaClassesHelper.getSensing(entity, _entityAsMob);
        lookControl.setLookAt(target, 30.0F, 30.0F);
        boolean goingForLostBall = this.entity instanceof SpinMaster spinMaster && spinMaster.ballManager.lostBall != null && !spinMaster.ballManager.ballUnderAttack;
        boolean rushing = isRushingWithSword(target, sensing);
        this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
        if (!goingForLostBall
                && (this.followingTargetEvenIfNotSeen || sensing.hasLineOfSight(target))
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
                if (this.runAwayPos == null && this.entity.getVehicle() == null && !rushing) {
                    navigation.moveTo((Path) null, this.speedModifier);
                }
            } else if (!navigation.moveTo(target, this.speedModifier)) {
                this.ticksUntilNextPathRecalculation += 15;
            }
        }

        if (!goingForLostBall && isWithinRangedAttackRange(entity, target) && sensing.hasLineOfSight(target)
                && !(LivingComponentAction.getCurEntityAction(this.entity) instanceof TightenSkinAbility.TightenSkin)) {
            boolean dodging = !(this.entity.getMainHandItem().getItem() instanceof SteelBallItem || this.entity.getOffhandItem().getItem() instanceof SteelBallItem)
                    && isUnderRangedThreat(this.entity, target) || hasRangedWeapon(target);
            if (rushing) {
                this.runAwayPos = null;
                this.strafingTime = 0;
                PathNavigation navigation = _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob);
                if (navigation.isDone() || this.entity.tickCount % 5 == 0) {
                    navigation.moveTo(target, 1.3);
                }
            } else if (this.retreatTicks > 0 || this.entity.distanceToSqr(target) < (this.entity.getHealth() < this.entity.getMaxHealth() * 0.35F ? 10 * 10 : 6 * 6)) {
                this.runAway(target, dodging);
            } else {
                if (this.entity.getVehicle() == null) _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).stop();
                this.runAwayPos = null;
                this.strafe(target, dodging);
            }
        } else {
            this.strafingTime = 0;
            this.wasDodging = false;
            this.runAwayPos = null;
        }

        if (this.entity.getVehicle() instanceof Saddleable && this.entity instanceof SpinMaster spinMaster && this.dashCooldown <= 0 && sensing.hasLineOfSight(target)) {
            if (canUseAbility(PlayerPower.get(spinMaster).getAbility("mount_dash"), target)) {
                if (this.entity.getHealth() < this.entity.getMaxHealth() * 0.35F && this.entity.distanceToSqr(target) < 10 * 10) {
                    this.entity.setYRot((float) (Mth.atan2(this.entity.getZ() - target.getZ(), this.entity.getX() - target.getX()) * Mth.RAD_TO_DEG) - 90.0F);
                    AbilityInput.keyPressMob(PlayerPower.get(spinMaster).getAbility("mount_dash"), this.entity, null, InputMethod.CLICK);
                    this.dashCooldown = 80;
                    this.retreatTicks = 40;
                } else if (this.entity.getHealth() >= this.entity.getMaxHealth() * 0.35F && this.entity.distanceToSqr(target) > 4 * 4 && this.entity.distanceToSqr(target) < 18 * 18) {
                    this.entity.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
                    AbilityInput.keyPressMob(PlayerPower.get(spinMaster).getAbility("mount_dash"), this.entity, null, InputMethod.CLICK);
                    this.dashCooldown = 100;
                    this.retreatTicks = 30;
                }
            }
        }

        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
        boolean sword = hasSword(this.entity);
        boolean tooClose = this.entity.distanceToSqr(target) < (sword ? 6 * 6 : 4 * 4);
        if (tooClose || !hasBall(this.entity) && isAimingRanged(this.entity, target)) {
            if (sword) this.checkAndPerformSwordAttack(target);
            else this.checkAndPerformDefence(target);
        }
        else if (isWithinRangedAttackRange(entity, target)) this.checkAndPerformRangedAttack(target);
    }

    public static boolean hasBall(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof SteelBallItem || entity.getOffhandItem().getItem() instanceof SteelBallItem;
    }

    public static boolean isBallToThrowCharged(LivingEntity entity) {
        ItemStack ball = entity.getMainHandItem().getItem() instanceof SteelBallItem ? entity.getMainHandItem() : entity.getOffhandItem();
        ItemSpinCharge charge = ball.get(AddonItemComponents.SPIN_CHARGE.get());
        return charge != null && charge.getSpinCharge() >= charge.getMaxSpinCharge() / 2;
    }

    public static boolean hasSword(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof SwordItem;
    }

    public boolean betweenAttacks() {
        return this.ticksUntilNextAttack > 0;
    }

    protected boolean isRushingWithSword(LivingEntity target, Sensing sensing) {
        return hasSword(this.entity) && this.isTimeToAttack() && this.retreatTicks <= 0
                && this.entity.getHealth() >= this.entity.getMaxHealth() * 0.35F
                && this.entity.distanceToSqr(target) < 6 * 6 && sensing.hasLineOfSight(target);
    }

    protected void checkAndPerformSwordAttack(LivingEntity target) {
        if (this.canPerformAttack(target)) {
            this.resetAttackCooldown();
            this.entity.swing(InteractionHand.MAIN_HAND);
            NpcPlayerActions.emulatePlayerAttack(this.entity, target);
            this.retreatTicks = 20;
            this.runAwayPos = null;
        }
    }

    private boolean strafingClockwise;
    private int strafingTime = 0;
    private int retreatTicks = 0;
    private boolean wasDodging = false;


    protected void strafe(LivingEntity target, boolean dodging) {
        double d0 = this.entity.distanceToSqr(target);
        if (--this.strafingTime <= 0) {
            if (this.entity.getRandom().nextFloat() < 0.5) {
                this.strafingClockwise = !this.strafingClockwise;
            }
            this.strafingTime = hasRangedWeapon(target) ? 6 + this.entity.getRandom().nextInt(10) : 15 + this.entity.getRandom().nextInt(25);
        }
        if (this.entity.getVehicle() != null) {
            if (_MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).isDone() || this.entity.tickCount % 10 == 0) {
                double angle = Math.atan2(this.entity.getZ() - target.getZ(), this.entity.getX() - target.getX()) + (this.strafingClockwise ? 0.7 : -0.7);
                _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).moveTo(target.getX() + Math.cos(angle) * 11, target.getY(), target.getZ() + Math.sin(angle) * 11, dodging ? 0.9 : 0.7);
            }
            return;
        }
        if (this._entityAsMob != null) {
            this._entityAsMob.lookAt(target, 30.0F, 30.0F);
        }
        for (SpinMaster other : this.entity.level().getEntitiesOfClass(SpinMaster.class, this.entity.getBoundingBox().inflate(5), other -> other != this.entity && other.getTarget() == target)) {
            double d1 = (other.getX() - this.entity.getX()) * Mth.cos(this.entity.getYRot() * Mth.DEG_TO_RAD) + (other.getZ() - this.entity.getZ()) * Mth.sin(this.entity.getYRot() * Mth.DEG_TO_RAD);
            this.strafingClockwise = d1 < 0;
        }

        float sideways = .6F;
        if (dodging) {
            if (!this.wasDodging) {
                this.strafingClockwise = !this.strafingClockwise;
            }
            sideways = 0.9f;
        }
        this.wasDodging = dodging;

        if (!this.canStrafeTo(0, this.strafingClockwise ? 1 : -1)) {
            this.strafingClockwise = !this.strafingClockwise;
            if (!this.canStrafeTo(0, this.strafingClockwise ? 1 : -1)) {
                sideways = 0;
            }
        }
        float forward = d0 > 12 * 12 && this.canStrafeTo(1, 0) && this.entity.getHealth() >= this.entity.getMaxHealth() * 0.35F ? 0.6F : 0;

        _MobAIVanillaClassesHelper.getMoveControl(entity, _entityAsMob)
                .strafe(forward, this.strafingClockwise ? sideways : -sideways);
    }


    private boolean canStrafeTo(float forward, float right) {
        if (_entityAsMob == null) return true;
        float f5 = Mth.sin(this.entity.getYRot() * Mth.DEG_TO_RAD);
        float f6 = Mth.cos(this.entity.getYRot() * Mth.DEG_TO_RAD);
        float f7 = forward * f6 - right * f5;
        float f8 = right * f6 + forward * f5;
        NodeEvaluator nodeEvaluator = _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).getNodeEvaluator();
        return nodeEvaluator == null || nodeEvaluator.getPathType(_entityAsMob,
                BlockPos.containing(this.entity.getX() + f7, this.entity.getBlockY(), this.entity.getZ() + f8)) == PathType.WALKABLE;
    }

    private Vec3 runAwayPos = null;
    private int ticksUntilNextRunAwaySearch = 0;

    protected void runAway(LivingEntity target, boolean dodging) {
        if (this.retreatTicks > 0) this.retreatTicks--;
        if (this.runAwayPos != null && !_MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).isDone() && --this.ticksUntilNextRunAwaySearch > 0) return;
        this.ticksUntilNextRunAwaySearch = 10;

        List<Mob> attackers = this.entity.level().getEntitiesOfClass(Mob.class, this.entity.getBoundingBox().inflate(8),
                mob -> mob != target && mob.getTarget() == this.entity);
        Vec3 threatPos = target.position();
        for (Mob attacker : attackers) {
            threatPos = threatPos.add(attacker.position());
        }
        threatPos = threatPos.scale(1.0 / (attackers.size() + 1));

        Vec3 away = this.entity.position().subtract(threatPos);
        double awayAngle = away.horizontalDistanceSqr() < 0.01 ? this.entity.getRandom().nextDouble() * Math.PI * 2 : Math.atan2(away.z, away.x);
        Vec3 best = null;
        double bestDistance = this.entity.position().distanceToSqr(threatPos) + 4;
        for (int i = 0; i < 6; i++) {
            double angle = awayAngle + (this.entity.getRandom().nextDouble() - 0.5) * Math.PI * 1.2;
            double distance = 6 + this.entity.getRandom().nextDouble() * 4;
            Path path = _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).createPath(
                    BlockPos.containing(this.entity.getX() + Math.cos(angle) * distance, this.entity.getY(), this.entity.getZ() + Math.sin(angle) * distance), 1);
            if (path == null || path.getEndNode() == null) continue;
            Vec3 end = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
            if (end.distanceToSqr(threatPos) > bestDistance) {
                best = end;
                bestDistance = end.distanceToSqr(threatPos);
            }
        }
        this.runAwayPos = best;

        if (this.runAwayPos != null) {
            _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).moveTo(this.runAwayPos.x, this.runAwayPos.y, this.runAwayPos.z, this.entity.getVehicle() != null ? 0.9 : 1.3D);
        } else {
            _MobAIVanillaClassesHelper.getNavigation(entity, _entityAsMob).stop();
            this.strafe(target, dodging);
        }
    }



    public static boolean isAimingRanged(LivingEntity entity, LivingEntity target) {
        if (target == null) return false;
        if (target.getViewVector(1).dot(entity.getEyePosition().subtract(target.getEyePosition()).normalize()) < 0.95) return false;
        if (target.isUsingItem() && (target.getUseItem().getItem() instanceof ProjectileWeaponItem || target.getUseItem().getItem() instanceof TridentItem) && target.getTicksUsingItem() >= 12) {
            return true;
        }
        if (target.isUsingItem() && isGun(target.getUseItem())) {
            return true;
        }
        return CrossbowItem.isCharged(target.getMainHandItem()) || CrossbowItem.isCharged(target.getOffhandItem());
    }

    public static boolean isGun(ItemStack stack) {
        return (stack.getItem() instanceof GunItem) || stack.is(AddonTags.Items.GUN);
    }

    public static boolean hasRangedWeapon(LivingEntity target) {
        if (target == null) return false;
        return target instanceof RangedAttackMob
                || target.getMainHandItem().getItem() instanceof ProjectileWeaponItem || target.getOffhandItem().getItem() instanceof ProjectileWeaponItem
                || target.getMainHandItem().getItem() instanceof TridentItem || target.getOffhandItem().getItem() instanceof TridentItem
                || isGun(target.getMainHandItem()) || isGun(target.getOffhandItem())
                || target.getMainHandItem().getItem() instanceof ProjectileItem && !(target.getMainHandItem().getItem() instanceof SteelBallItem);
    }

    public static boolean isUnderRangedThreat(LivingEntity entity, LivingEntity target) {
        if (isAimingRanged(entity, target)) return true;
        if (target != null && (isGun(target.getMainHandItem()) || isGun(target.getOffhandItem()))
                && target.getViewVector(1).dot(entity.getEyePosition().subtract(target.getEyePosition()).normalize()) > 0.97) {
            return true;
        }
        return !entity.level().getEntitiesOfClass(Projectile.class, entity.getBoundingBox().inflate(6), projectile -> {
            Vec3 movement = projectile.position().subtract(projectile.xo, projectile.yo, projectile.zo);
            return projectile.getOwner() != entity && movement.lengthSqr() >= 0.01
                    && movement.normalize().dot(entity.getBoundingBox().getCenter().subtract(projectile.position()).normalize()) > 0.8;
        }).isEmpty();
    }

    protected boolean canUseAbility(Ability ability, LivingEntity target) {
        AbilityUsageContext ctxInstance = new AbilityUsageContext(PlayerPower.get(entity), TimeStopEffect.getIsFrozenInTime(entity));
        return ability.checkConditions(ctxInstance) == ConditionCheck.POSITIVE;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.canPerformAttack(target) && this.entity instanceof SpinMaster spinMaster) {
            this.resetAttackCooldown();
            this.entity.swing(InteractionHand.MAIN_HAND);
            Ability spinPush = PlayerPower.get(spinMaster).getAbility("spin_push");
            if (canUseAbility(spinPush, target)) {
                AbilityInput.keyPressMob(spinPush, this.entity, null, InputMethod.CLICK);
            }
            this.retreatTicks = 15;
        }
    }

    protected boolean canPerformRangedAttack(LivingEntity target) {
        return this.isTimeToAttack() && isWithinRangedAttackRange(this.entity, target) && _MobAIVanillaClassesHelper.getSensing(this.entity, _entityAsMob).hasLineOfSight(target);
    }

    protected void checkAndPerformRangedAttack(LivingEntity target) {
        if (this.canPerformRangedAttack(target) && this.entity instanceof SpinMaster spinMaster) {
            if (!this.entity.level().getEntitiesOfClass(SteelBallProjectile.class, this.entity.getBoundingBox().inflate(64), ball -> ball.getOwner() == this.entity).isEmpty()
                    && (this.entity.getMainHandItem().getItem() instanceof SteelBallItem || this.entity.getOffhandItem().getItem() instanceof SteelBallItem)
                    && isUnderRangedThreat(this.entity, target)) {
                return;
            }
            if (hasBall(this.entity) && !isBallToThrowCharged(this.entity)) return;
            for (SpinMaster other : this.entity.level().getEntitiesOfClass(SpinMaster.class, this.entity.getBoundingBox().inflate(32), other -> other != this.entity)) {
                if (other.getTarget() == target && this.entity.level().getGameTime() - other.lastThrowTick < 10) {
                    return;
                }
                if (other.getBoundingBox().inflate(0.5).clip(this.entity.getEyePosition(), target.getEyePosition()).isPresent()) {
                    return;
                }
            }
            this.resetAttackCooldown();
            spinMaster.lastThrowTick = this.entity.level().getGameTime();
            Ability ballThrow = PlayerPower.get(spinMaster).getAbility(spinMaster.pickThrow(target));
            Ability projectileThrow = PlayerPower.get(spinMaster).getAbility("throw_projectile");

            if (canUseAbility(ballThrow, target)) {
                boolean hasSecondBall = this.entity.getMainHandItem().getItem() instanceof SteelBallItem
                        && this.entity.getOffhandItem().getItem() instanceof SteelBallItem;
                AbilityInput.keyPressMob(ballThrow, this.entity, null, InputMethod.CLICK);
                if (hasSecondBall) {
                    this.ticksUntilNextAttack = 8;
                }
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
            if (target != null && !entity.level().getEntitiesOfClass(SteelBallProjectile.class, entity.getBoundingBox().inflate(64), ball -> ball.getOwner() == entity).isEmpty()
                    && hasBall(entity) && isBallToThrowCharged(entity)) {
                releaseChargeSpin();
                return;
            }
            ChargeSpinAbility chargeSpin = (ChargeSpinAbility) PlayerPower.get(spinMaster).getAbility("charge_spin");
            ItemStack mainHandBall = entity.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack offHandBall = entity.getItemInHand(InteractionHand.OFF_HAND);
            ItemSpinCharge mainHandBallSpinCharge = hasSword(entity) ? null : SpinUtil.getOrCreateStackSpinCharge(mainHandBall);
            ItemSpinCharge offHandBallSpinCharge = SpinUtil.getOrCreateStackSpinCharge(offHandBall);
            if (shouldKeepCharging(target, mainHandBallSpinCharge, offHandBallSpinCharge)) {
                boolean charging = LivingComponentAction.getCurEntityAction(this.entity) instanceof ChargeSpinAbility.ChargeSpin;
                if (!charging) releaseChargeSpin();
                if (heldAbility == null && !charging) {
                    heldAbility = AbilityInput.keyPressMob(chargeSpin, this.entity, null, InputMethod.HOLD);
                }
            } else {
                releaseChargeSpin();
            }
        }
    }

    private void releaseChargeSpin() {
        if (heldAbility == null) return;
        AbilityInput.keyRelease(heldAbility.keyId, entity);
        heldAbility = null;
    }

    protected void checkAndPerformDefence(LivingEntity target) {
        if (this.isTimeToAttack() && this.entity.distanceToSqr(target) < 4 * 4 && _MobAIVanillaClassesHelper.getSensing(this.entity, _entityAsMob).hasLineOfSight(target)
                && this.entity instanceof SpinMaster spinMaster) {
            this.resetAttackCooldown();
            this.entity.swing(InteractionHand.MAIN_HAND);
            AbilityInput.keyPressMob(PlayerPower.get(spinMaster).getAbility("spin_push"), this.entity, null, InputMethod.CLICK);
            this.retreatTicks = 20;
        }
    }
}
