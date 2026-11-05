package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.entity.LivingEntity;

public class CactusSource extends ThornySource {
    public CactusSource() {
        super(2);
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        for (LivingEntity entity : minion.level().getEntitiesOfClass(LivingEntity.class, minion.getBoundingBox().inflate(0.05),
                entity -> entity != minion && !minion.isAlliedTo(entity))) {
            entity.hurt(minion.damageSources().cactus(), 1);
        }
    }
}
