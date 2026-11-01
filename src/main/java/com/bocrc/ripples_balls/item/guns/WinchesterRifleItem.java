package com.bocrc.ripples_balls.item.guns;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import java.util.List;

public class WinchesterRifleItem extends GunItem {
    public static final int MAX_AMMO = 6;
    private static final FireMode NORMAL_FIRE = new FireMode(1, 0, 1, 1f, 1);
    public WinchesterRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getMaxAmmo() {
        return MAX_AMMO;
    }

    @Override
    public int getReloadTicks() {
        return 1;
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
        return List.of(new ItemStack(Items.IRON_NUGGET, 6), new ItemStack(Items.GUNPOWDER, 1), new ItemStack(Items.PAPER, 2));
    }

    @Override
    protected FireMode getFireMode() {
        return NORMAL_FIRE;
    }
}
