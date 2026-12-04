package com.bocrc.ripples_balls.item.guns;

import com.bocrc.ripples_balls.init.AddonEnchantments;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class RevolverGunItem extends GunItem {
    public static final int MAX_AMMO = 6;
    private static final FireMode NORMAL_FIRE = new FireMode(6, 0, 12, 2.5f, 1);
    private static final FireMode RAPID_FIRE = new FireMode(4, 4, 3, 3.5f, 1);
    private static final FireMode DEADEYE_FIRE = new FireMode(6, 0, 6, 1.5f, 1);

    public RevolverGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public Vector3f getFirstPersonAimView() {
        return new Vector3f(3, 0.67f, -3);
    }

    @Override
    public Vec3 getMuzzleOffset(boolean aiming) {
        return aiming ? new Vec3(0, -0.11, 1.11) : new Vec3(0.24, -0.25, 1.42);
    }

    @Override
    public String getPlayerAnimName() {
        return "revolver";
    }

    @Override
    public Vector3f getFirstPersonView() {
        return new Vector3f(0.6f, -0.4f, -7);
    }

    @Override
    protected SoundEvent getShotSound() {
        return AddonSoundEvents.REVOLVER_SHOT.get();
    }

    @Override
    protected SoundEvent getNoAmmoSound() {
        return AddonSoundEvents.REVOLVER_NO_AMMO.get();
    }

    @Override
    protected SoundEvent getReloadSound() {
        return AddonSoundEvents.REVOLVER_RELOAD.get();
    }

    @Override
    protected SoundEvent getRoundLoadSound() {
        return AddonSoundEvents.REVOLVER_ROUND_LOAD.get();
    }

    @Override
    protected SoundEvent getReloadEndSound() {
        return AddonSoundEvents.REVOLVER_RELOAD_CLOSE.get();
    }

    @Override
    public int getMaxAmmo() {
        return MAX_AMMO;
    }

    @Override
    public ReloadTiming getReloadTiming() {
        return new ReloadTiming(0.8f, 0.24f, 0.9f, 6);
    }

    @Override
    public List<ItemStack> getFullReloadCost() {
        return List.of(new ItemStack(Items.IRON_NUGGET, 6), new ItemStack(Items.GUNPOWDER, 1));
    }

    @Override
    protected FireMode getFireMode() {
        return NORMAL_FIRE;
    }

    @Override
    public FireMode getCtrlFireMode(ItemStack gun, Level level) {
        return AddonEnchantments.getLevel(gun, AddonEnchantments.DEADEYE, level) > 0 ? DEADEYE_FIRE : RAPID_FIRE;
    }

    @Override
    protected LivingEntity findAimTarget(Player player, FireMode mode) {
        if (mode != DEADEYE_FIRE) {
            return null;
        }

        Vec3 eyes = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.906;
        int deadEyeRange = 18;
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(deadEyeRange))) {
            if (entity == player || !entity.isAlive() || entity.isSpectator() || !(entity instanceof Mob || entity instanceof Player))
                continue;
            if (player.isAlliedTo(entity) || entity instanceof OwnableEntity pet && pet.getOwner() == player) continue;

            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() * 0.6, 0).subtract(eyes);
            if (toEntity.length() > deadEyeRange) continue;

            double dot = toEntity.normalize().dot(look);
            if (dot > bestDot && player.hasLineOfSight(entity)) {
                best = entity;
                bestDot = dot;
            }
        }
        return best;
    }
}
