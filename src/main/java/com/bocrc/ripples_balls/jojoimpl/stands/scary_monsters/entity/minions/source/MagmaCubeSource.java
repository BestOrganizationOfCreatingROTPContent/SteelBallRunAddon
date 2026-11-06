package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class MagmaCubeSource extends BurningSource {
    @Override
    public boolean fall(ScaryMonstersMinion minion, float distance) {
        minion._pendingBounce = Mth.sqrt(2 * 0.08F * distance) * 0.8F;
        return true;
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        super.tick(minion);
        if (minion._pendingBounce < 0.1F) return;

        minion.setDeltaMovement(minion.getDeltaMovement().multiply(1, 0, 1).add(0, minion._pendingBounce, 0));
        minion.hasImpulse = true;
        minion.hurtMarked = true;
        minion.playSound(SoundEvents.MAGMA_CUBE_SQUISH, 1, 1);
        minion._pendingBounce = 0;
    }
}