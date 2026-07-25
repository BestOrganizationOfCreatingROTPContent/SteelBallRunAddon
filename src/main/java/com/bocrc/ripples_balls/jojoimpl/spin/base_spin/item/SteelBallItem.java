package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.UUID;

public class SteelBallItem extends Item implements ProjectileItem, IClientItemExtensions {

    public SteelBallItem(Item.Properties properties) {
        super(properties);
    }

    public static float getMaxSpinCharge(){
        return 50;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
        ball.set(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(UUID.randomUUID(), 50, 0, 0, false, false));
        return ball;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new SteelBallProjectile(null, level, stack, SteelBallProjectile.BallThrow.BASE_THROW);

    }

    public static ItemStack withSpinCharge(float spinCharge) {
        ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
        ball.set(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(UUID.randomUUID(), 50, spinCharge, 0, false, false));
        ball.set(DataComponents.DYED_COLOR, new DyedItemColor(0x26C050, true));
        return ball;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x28D658;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        ItemSpinCharge spinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge == null) return 0;
        return Math.round((float)spinCharge.getSpinCharge() * 12 / (float)spinCharge.getMaxSpinCharge());
    }

    @Override
    public int getDefaultDyeColor(ItemStack stack) {
        return 0xFFFFFFFF;
    }
}
