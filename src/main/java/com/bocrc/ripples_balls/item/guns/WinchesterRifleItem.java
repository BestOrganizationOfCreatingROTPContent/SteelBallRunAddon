package com.bocrc.ripples_balls.item.guns;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class WinchesterRifleItem extends GunItem {
    public static final int MAX_AMMO = 10;
    private static final FireMode NORMAL_FIRE = new FireMode(8, 0, 17, 3, 1);

    public WinchesterRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected SoundEvent getShotSound() {
        return AddonSoundEvents.WINCHESTER_SHOT.get();
    }

    @Override
    protected SoundEvent getNoAmmoSound() {
        return AddonSoundEvents.WINCHESTER_NO_AMMO.get();
    }

    @Override
    protected SoundEvent getRoundLoadSound() {
        return AddonSoundEvents.WINCHESTER_ROUND_LOAD.get();
    }

    @Override
    protected SoundEvent getReloadEndSound() {
        return AddonSoundEvents.WINCHESTER_RELOAD.get();
    }

    @Override
    public int getMaxAmmo() {
        return MAX_AMMO;
    }

    @Override
    public ReloadTiming getReloadTiming() {
        return new ReloadTiming(0.45f, 0.33f, 0.57f, 6);
    }

    @Override
    public Vec3 getMuzzleOffset(boolean aiming) {
        return aiming ? new Vec3(0, -0.04, 1.9) : new Vec3(0.12, -0.22, 2.22);
    }

    @Override
    public float getAimFovModifier() {
        return 0.6f;
    }

    @Override
    public Vector3f getFirstPersonAimView() {
        return new Vector3f(3, 0.67f, -5);
    }

    @Override
    public String getPlayerAnimName() {
        return "winchester";
    }

    @Override
    public Vector3f getFirstPersonView() {
        return new Vector3f(0.8f, -0.8f, -9);
    }

    @Override
    public List<ItemStack> getFullReloadCost() {
        return List.of(new ItemStack(Items.IRON_NUGGET, 9), new ItemStack(Items.GUNPOWDER, 3));
    }

    @Override
    protected FireMode getFireMode() {
        return NORMAL_FIRE;
    }
}
