package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersSwimmableMinion;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class FreezingWaterSource extends FreezingSource {
    @Override
    public void tick(ScaryMonstersMinion minion) {
        Level level = minion.level();
        if (minion.tickCount % 5 != 0 || minion instanceof ScaryMonstersSwimmableMinion) return;

        BlockPos feet = minion.blockPosition();
        boolean floating = level.getFluidState(feet).is(FluidTags.WATER);
        BlockPos center = floating ? feet : feet.below();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            if (level.getBlockState(pos).is(Blocks.WATER) && level.getFluidState(pos).isSource() && level.getBlockState(pos.above()).isAir()) {
                level.setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
                level.scheduleTick(pos, Blocks.FROSTED_ICE, Mth.nextInt(minion.getRandom(), 60, 120));
            }
        }
        if (floating && level.getBlockState(feet).is(Blocks.FROSTED_ICE)) {
            minion.setPos(minion.getX(), feet.getY() + 1, minion.getZ());
        }
    }
}
