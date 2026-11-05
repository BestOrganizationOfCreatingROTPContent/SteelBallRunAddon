package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;

public class CakeSource extends MinionSource {
    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (!player.canEat(false)) return InteractionResult.PASS;
        if (!(minion.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;

        player.getFoodData().eat(2, 0.1F);
        player.awardStat(Stats.EAT_CAKE_SLICE);
        minion.playSound(SoundEvents.GENERIC_EAT, 1, 1);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CAKE.defaultBlockState()),
                minion.getX(), minion.getY(0.5), minion.getZ(), 20, 0.2, 0.2, 0.2, 0.1);

        int bites = minion.getBites() + 1;
        if (bites > CakeBlock.MAX_BITES) {
            minion.discard();
        } else {
            minion.setBites(bites);
            minion.becomeBlock(Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES, bites));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        if (minion.sourceBlock != null && minion.getBites() == 0) {
            minion.setBites(minion.sourceBlock.getValue(CakeBlock.BITES));
        }
    }
}
