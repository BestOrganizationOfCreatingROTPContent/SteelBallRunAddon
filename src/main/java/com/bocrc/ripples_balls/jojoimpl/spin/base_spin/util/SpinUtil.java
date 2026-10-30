package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SpinUtil {

    public static ItemSpinCharge getOrCreateStackSpinCharge(ItemStack stack) {
        ItemSpinCharge stackSpinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
        if (stackSpinCharge == null && stack.getCount() == 1) {
            stack.set(AddonItemComponents.SPIN_CHARGE.get(), new ItemSpinCharge());
        }
        return stack.get(AddonItemComponents.SPIN_CHARGE.get());
    }

    public static boolean isBlockGoldenRatioExample(Level level, BlockPos pos) {
        return pos != null && level.getBlockState(pos).is(AddonTags.Blocks.GOLDEN_RATIO_REFERENCE);
    }

    public static boolean isEntityGoldenRatioExample(Entity entity) {
        return entity != null && entity.getType().is(AddonTags.EntityTypes.GOLDEN_RATIO_REFERENCE);
    }
}
