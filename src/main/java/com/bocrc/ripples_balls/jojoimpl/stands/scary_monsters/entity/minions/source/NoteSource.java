package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;

public class NoteSource extends MinionSource {
    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        minion.becomeBlock(minion.sourceBlockOr(Blocks.NOTE_BLOCK).cycle(NoteBlock.NOTE));
        play(minion);
        return InteractionResult.CONSUME;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        play(minion);
        return amount;
    }

    private void play(ScaryMonstersMinion minion) {
        BlockState state = minion.sourceBlockOr(Blocks.NOTE_BLOCK);
        int note = state.getValue(NoteBlock.NOTE);
        minion.level().playSeededSound(null, minion.getX(), minion.getY(), minion.getZ(), state.getValue(NoteBlock.INSTRUMENT).getSoundEvent(),
                SoundSource.RECORDS, 3, NoteBlock.getPitchFromNote(note), minion.getRandom().nextLong());
        ((ServerLevel) minion.level()).sendParticles(ParticleTypes.NOTE, minion.getX(), minion.getY(1) + 0.2, minion.getZ(), 0, note / 24.0, 0, 0, 1);
    }
}
