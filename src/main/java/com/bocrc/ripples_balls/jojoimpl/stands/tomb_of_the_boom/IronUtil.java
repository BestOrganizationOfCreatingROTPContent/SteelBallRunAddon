package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.init.AddonTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class IronUtil {
    public static boolean blockContainsIron(BlockState state) {
        return state.is(AddonTags.Blocks.CONTAINS_IRON);
    }

    public static boolean itemContainsIron(ItemStack itemStack) {
        return itemStack.is(AddonTags.Items.CONTAINS_IRON);
    }
}
