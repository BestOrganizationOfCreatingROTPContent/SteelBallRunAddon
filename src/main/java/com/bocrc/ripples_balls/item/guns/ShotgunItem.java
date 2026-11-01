package com.bocrc.ripples_balls.item.guns;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.List;

public class ShotgunItem extends GunItem {
    public static final int MAX_AMMO = 6;
    private static final FireMode NORMAL_FIRE = new FireMode(1, 0, 1, 1, 1);

    public ShotgunItem(Properties properties) {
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
}
