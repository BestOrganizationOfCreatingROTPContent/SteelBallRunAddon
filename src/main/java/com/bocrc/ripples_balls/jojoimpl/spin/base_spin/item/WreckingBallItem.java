package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.UUID;

public class WreckingBallItem extends SteelBallItem {
    public WreckingBallItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack ball = WreckingBallItem.withSpinCharge(0);
        ItemSpinCharge noId = ball.get(AddonItemComponents.SPIN_CHARGE).copy();
        noId.setId(RipplesAddon.DEFAULT_UUID);
        ball.set(AddonItemComponents.SPIN_CHARGE, noId);
        return ball;
    }

    public static ItemStack withSpinCharge(float spinCharge) {
        return WreckingBallItem.withSpinChargeAndColor(spinCharge, 0xFF8B22);
    }

    public static ItemStack withSpinChargeAndColor(float spinCharge, int color) {
        ItemStack ball = new ItemStack(AddonItems.WRECKING_BALL.get());
        ball.set(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(
                UUID.randomUUID(),
                50,
                spinCharge,
                false,
                false,
                100));
        ball.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        return ball;
    }
}
