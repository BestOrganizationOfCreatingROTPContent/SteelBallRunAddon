package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util;

import com.bocrc.ripples_balls.init.AddonTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class GoldenRatioUtil {
    public static boolean isBlockGoldenRatioExample(Level level, BlockPos pos) {
        return pos != null && level.getBlockState(pos).is(AddonTags.Blocks.GOLDEN_RATIO_REFERENCE);
    }

    public static boolean isEntityGoldenRatioExample(Entity entity) {
        return entity != null && entity.getType().is(AddonTags.EntityTypes.GOLDEN_RATIO_REFERENCE);
    }
}
