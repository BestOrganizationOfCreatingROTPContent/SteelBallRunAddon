package com.bocrc.ripples_balls.jojoimpl.stands.wired;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.WiredPotView;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

// maybe it's better to do global util for everyone
public class WiredUtil {
    public static WiredPortalEffect getPortal(LivingEntity user) {
        StandPower power = StandPower.get(user);
        return power != null? power.userStandEffects.getEffectOfType(AddonStandEffects.WIRED_PORTAL.get()).orElse(null): null;
    }

    public static boolean isWiredSummoned(LivingEntity user) {
        StandPower stand = StandPower.get(user);
        return stand != null && stand.getPowerType() == AddonStands.WIRED.get() && stand.isSummoned();
    }

    public static boolean hasSkill(LivingEntity user, String skill) {
        StandPower stand = StandPower.get(user);
        return stand != null && stand.getCurTypeData() != null && stand.getCurTypeData().isSkillUnlocked(skill);
    }

    public static BlockPos getActivePotPos(LivingEntity user) {
        if (user.level().isClientSide()) {
            return WiredPotView.isActive? WiredPotView.potPos: null;
        }
        WiredPortalEffect portal = getPortal(user);
        return portal != null? portal.pos: null;
    }

    public static boolean hasPotHook(LivingEntity user, int slot) {
        if (user.level().isClientSide()) {
            return WiredPotView.isActive && (slot == 0? WiredPotView.LEFT_HOOK: WiredPotView.RIGHT_HOOK).pos != null;
        }
        WiredPortalEffect portal = getPortal(user);
        return portal != null && portal.getHook(slot) != null;
    }

    public static List<WiredHookEntity> getUserHooks(LivingEntity user) {
        return user.level().getEntitiesOfClass(WiredHookEntity.class, user.getBoundingBox().inflate(96.0),
                hook -> hook.isAlive() && hook.getOwner() == user);
    }

    public static WiredHookEntity getSlotHook(LivingEntity user, int slot) {
        return getUserHooks(user).stream().filter(hook -> hook.getSlot() == slot).findFirst().orElse(null);
    }

    public static WiredHookEntity getMouthHook(LivingEntity user, int slot) {
        return getUserHooks(user).stream().filter(hook -> hook.getSlot() == slot && !hook.hasPortalAnchor()).findFirst().orElse(null);
    }

    public static double getCauldronWaterY(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.WATER_CAULDRON)) {
            return pos.getY() + (6 + 3 * state.getValue(LayeredCauldronBlock.LEVEL)) / 16.0;
        }
        return pos.getY() + 0.9375;
    }

    public static Vec3 getCauldronWaterCenter(Level level, BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, getCauldronWaterY(level, pos), pos.getZ() + 0.5);
    }

    public static Vec3 getWaterAimOffset(LivingEntity user) {
        BlockPos potPos = getActivePotPos(user);
        if (potPos == null || !user.level().getBlockState(potPos).is(Blocks.WATER_CAULDRON)) return null;

        double waterY = getCauldronWaterY(user.level(), potPos);
        Vec3 eyePos = user.getEyePosition();
        Vec3 lookVec = user.getLookAngle();
        if (lookVec.y > -0.01 || eyePos.y <= waterY) return null;

        double distance = (waterY - eyePos.y) / lookVec.y;
        if (distance > 6.0) return null;

        Vec3 hitPos = eyePos.add(lookVec.scale(distance));
        double u = (hitPos.x - potPos.getX() - 0.125) / 0.75;
        double v = (hitPos.z - potPos.getZ() - 0.125) / 0.75;
        if (u < 0.0 || u > 1.0 || v < 0.0 || v > 1.0) return null;

        return new Vec3((u - 0.5) * WiredPortalEffect.TERRAIN_RADIUS, 0.0, (v - 0.5) * WiredPortalEffect.TERRAIN_RADIUS);
    }

    public static void faceAlong(Entity entity, Vec3 dir) {
        entity.setYRot(MathUtil.yRotDegFromVec(dir));
        entity.setXRot(MathUtil.xRotDegFromVec(dir));
        while (entity.getYRot() - entity.yRotO < -180) entity.yRotO -= 360;
        while (entity.getYRot() - entity.yRotO >= 180) entity.yRotO += 360;
        while (entity.getXRot() - entity.xRotO < -180) entity.xRotO -= 360;
        while (entity.getXRot() - entity.xRotO >= 180) entity.xRotO += 360;
    }

    public static Vec3 getAttachPos(Entity entity) {
        return entity.position().add(0.0, entity.getBbHeight() * 0.55, 0.0);
    }

    public static Vec3 getBaitAttachPos(Entity bait, float partialTick) {
        return bait instanceof ItemFrame? bait.getPosition(partialTick): bait.getPosition(partialTick).add(0.0, bait.getBbHeight() * 0.55, 0.0);
    }

    public static Vec3 predictTargetPos(Entity target, Vec3 fromPos, double speed) {
        Vec3 velocity = target.getDeltaMovement();
        Vec3 movement = target.position().subtract(target.xo, target.yo, target.zo);
        if (movement.lengthSqr() > velocity.lengthSqr()) {
            velocity = movement;
        }
        if (velocity.lengthSqr() > 4.0) {
            velocity = velocity.normalize().scale(2.0);
        }
        Vec3 targetCenter = getAttachPos(target);
        return targetCenter.add(velocity.scale(fromPos.distanceTo(targetCenter) / speed));
    }
}
