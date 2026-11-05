package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BedSource extends ExplodesOnHitSource {
    public BedSource() {
        super(5);
    }

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().dimensionType().bedWorks()) return InteractionResult.PASS;
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        bang(minion);
        return InteractionResult.CONSUME;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        return minion.level().dimensionType().bedWorks() ? amount : super.hurt(minion, source, amount);
    }

    @Override
    protected void bang(ScaryMonstersMinion minion) {
        minion.discard();
        minion.level().explode(minion, minion.getX(), minion.getY(0.5), minion.getZ(), _power, true, Level.ExplosionInteraction.BLOCK);
    }
}
