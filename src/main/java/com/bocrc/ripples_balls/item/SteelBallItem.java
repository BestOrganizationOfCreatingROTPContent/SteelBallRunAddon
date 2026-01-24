package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.ItemSpinCharge;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class SteelBallItem extends Item implements ProjectileItem {

    public SteelBallItem(Item.Properties properties) {
        super(properties);
    }

    public static float getMaxSpinCharge(){
        return 50;
    }
    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new SteelBallProjectile(null, level, stack);

    }
public static ItemStack withSpinCharge(float spinCharge) {
    ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
    ball.set(AddonItemDataComponents.SPIN_CHARGE, new ItemSpinCharge(50, spinCharge, 0, false, false));
    return ball;
}
}
