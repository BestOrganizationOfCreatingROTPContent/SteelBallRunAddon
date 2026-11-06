package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.entity.LivingEntity;

public class MagmaBlockSource extends MeltingSource {
    @Override
    public void tick(ScaryMonstersMinion minion) {
        super.tick(minion);
        if (minion.tickCount % 10 != 0) return;

        for (LivingEntity living : minion.level().getEntitiesOfClass(LivingEntity.class, minion.getBoundingBox().inflate(0.05), e -> e != minion && !minion.isAlliedTo(e)
                && !e.isSteppingCarefully() && !e.fireImmune())) {
            living.hurt(minion.damageSources().hotFloor(), 1);
        }
    }
}
