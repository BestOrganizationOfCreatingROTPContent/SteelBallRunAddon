package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MeltingSource extends BurningSource {
    @Override
    public void tick(ScaryMonstersMinion minion) {
        super.tick(minion);
        Level level = minion.level();
        if (minion.tickCount % 5 != 0 || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        BlockPos feet = minion.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-1, -1, -1), feet.offset(1, 0, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE)) {
                level.setBlockAndUpdate(pos, level.dimensionType().ultraWarm() ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState());
            } else if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) {
                level.removeBlock(pos, false);
            } else if (pos.getY() == feet.getY() && state.canBeReplaced() && state.ignitedByLava() && state.getFluidState().isEmpty()
                    && minion.getRandom().nextInt(3) == 0 && Blocks.FIRE.defaultBlockState().canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        }
    }
}
