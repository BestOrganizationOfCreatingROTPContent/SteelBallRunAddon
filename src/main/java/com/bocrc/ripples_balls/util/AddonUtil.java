package com.bocrc.ripples_balls.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class AddonUtil {
    /**
    * @return list of block positions in a square area
     */
    public static List<BlockPos> getBlockInSqArea(Level level, BlockPos center, int range, Predicate<BlockState> predicate) {
        List<BlockPos> positions = new ArrayList<>();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos targetedPos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (predicate.test(level.getBlockState(targetedPos))) {
                        positions.add(targetedPos);
                    }
                }
            }
        }

        return positions;
    }
}
