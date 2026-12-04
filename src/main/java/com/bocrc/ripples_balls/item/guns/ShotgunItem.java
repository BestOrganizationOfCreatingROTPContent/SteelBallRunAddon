package com.bocrc.ripples_balls.item.guns;

import com.bocrc.ripples_balls.init.AddonEnchantments;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import java.util.List;

public class ShotgunItem extends GunItem {
    public static final int MAX_AMMO = 2;
    private static final FireMode NORMAL_FIRE = new FireMode(1.5f, 5, 15, 6, 8);

    public ShotgunItem(Properties properties) {
        super(properties);
    }

    @Override
    protected SoundEvent getShotSound() {
        return AddonSoundEvents.SHOTGUN_SHOT.get();
    }

    @Override
    protected SoundEvent getNoAmmoSound() {
        return AddonSoundEvents.SHOTGUN_NO_AMMO.get();
    }

    @Override
    protected SoundEvent getRoundLoadSound() {
        return AddonSoundEvents.SHOTGUN_RELOAD.get();
    }

    @Override
    protected SoundEvent getReloadEndSound() {
        return null;
    }

    @Override
    public int getMaxAmmo() {
        return MAX_AMMO;
    }

    @Override
    public ReloadTiming getReloadTiming() {
        return new ReloadTiming(0.5f, 0.5f, 0.5f, 2);
    }

    @Override
    public Vector3f getFirstPersonAimView() {
        return new Vector3f(3, 0.67f, -5);
    }

    @Override
    public String getPlayerAnimName() {
        return "shotgun";
    }

    @Override
    public Vector3f getFirstPersonView() {
        return new Vector3f(0.8f, 1.4f, -9);
    }

    @Override
    public List<ItemStack> getFullReloadCost() {
        return List.of(new ItemStack(Items.IRON_NUGGET, 12), new ItemStack(Items.GUNPOWDER, 2), new ItemStack(Items.PAPER, 2));
    }

    @Override
    protected FireMode getFireMode() {
        return NORMAL_FIRE;
    }

    @Override
    public FireMode getCtrlFireMode(ItemStack gun, Level level) {
        return null;
    }

    @Override
    public void kickCameraWhenShooting(Player player, FireMode mode) {
        super.kickCameraWhenShooting(player, mode);
        if (AddonEnchantments.getLevel(player.getMainHandItem(), AddonEnchantments.KICKBACK, player.level()) > 0) {
            float kickbackPower = 1.1f;
            player.push(player.getLookAngle().scale(-kickbackPower).add(0, 0.25, 0));
        }
    }
}
