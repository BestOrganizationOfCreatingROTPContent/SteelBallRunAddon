package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;

public class LeverSource extends RedstoneSource {
    public LeverSource() {
        super(15);
    }

    @Override
    public int redstoneSignal(ScaryMonstersMinion minion) {
        return minion.sourceBlockOr(Blocks.LEVER).getValue(LeverBlock.POWERED) ? super.redstoneSignal(minion) : 0;
    }

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        minion.becomeBlock(minion.sourceBlockOr(Blocks.LEVER).cycle(LeverBlock.POWERED));
        minion.playSound(SoundEvents.LEVER_CLICK, 1, redstoneSignal(minion) > 0 ? 0.6F : 0.5F);
        return InteractionResult.CONSUME;
    }
}
