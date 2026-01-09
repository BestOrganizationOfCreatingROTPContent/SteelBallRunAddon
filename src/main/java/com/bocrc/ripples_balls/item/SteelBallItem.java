package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.spin.ItemSpinCharge;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.init.ModItems;
import com.github.standobyte.jojo.mc.item.component.StandWrittenOnDisc;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SteelBallItem extends Item /*implements ProjectileItem*/ {

    public SteelBallItem(Item.Properties properties) {
        super(properties);
    }

    public static float getMaxSpinCharge(){
        return 50;
    }
//    @Override
//    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
//        return null;
//
//    }
public static ItemStack withSpinCharge(float spinCharge) {
    ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
    ball.set(AddonItemDataComponents.SPIN_CHARGE, new ItemSpinCharge(50, spinCharge, 0));
    return ball;
}
}
