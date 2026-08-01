package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.entity.projectile.ExplosiveProjectile;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class ThrowableExplosiveItem extends Item implements ProjectileItem {
    public ThrowableExplosiveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        int toThrow = player.isShiftKeyDown()? 1: Math.min(8, stack.getCount());

        for (int i = 0; i < toThrow; i++) {
            ExplosiveProjectile explosive = new ExplosiveProjectile(player, level, stack, 90 - (8 * toThrow + i));
            explosive.shootFromRotation(player, 1f, 1.2f * toThrow);
            level.addFreshEntity(explosive);
        }

        if (!player.getAbilities().instabuild)
            stack.consume(toThrow, player);
        player.getCooldowns().addCooldown(stack.getItem(), (toThrow - 1) * 10);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        return new ExplosiveProjectile(null, level, itemStack);
    }
}
